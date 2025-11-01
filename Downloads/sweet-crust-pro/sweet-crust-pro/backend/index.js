const express = require('express');
const cors = require('cors');
const mysql = require('mysql2/promise');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
require('dotenv').config();

const app = express();
app.use(cors());
app.use(express.json());

const pool = mysql.createPool({
  host: process.env.DB_HOST || 'localhost',
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || '',
  database: process.env.DB_NAME || 'sweet_crust_pro',
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0
});

const JWT_SECRET = process.env.JWT_SECRET || 'devsecret';

async function initDb(){
  const conn = await pool.getConnection();
  try{
    await conn.query(`
      CREATE TABLE IF NOT EXISTS users (
        id INT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(100) UNIQUE NOT NULL,
        password VARCHAR(255) NOT NULL,
        role VARCHAR(50) DEFAULT 'staff',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
      );
    `);
    await conn.query(`
      CREATE TABLE IF NOT EXISTS orders (
        id INT AUTO_INCREMENT PRIMARY KEY,
        order_id VARCHAR(100) NOT NULL,
        customer_name VARCHAR(255) NOT NULL,
        product_ordered VARCHAR(100) NOT NULL,
        quantity INT NOT NULL,
        order_date DATE NOT NULL,
        order_status VARCHAR(50) NOT NULL,
        total_price DECIMAL(10,2) DEFAULT 0,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
      );
    `);
    console.log('DB initialized');
  }finally{
    conn.release();
  }
}

// Auth helpers
function generateToken(user){
  return jwt.sign({ id: user.id, username: user.username, role: user.role }, JWT_SECRET, { expiresIn: '8h' });
}

async function authenticate(req, res, next){
  const header = req.headers['authorization'];
  if(!header) return res.status(401).json({ error: 'Missing auth' });
  const token = header.split(' ')[1];
  try{
    const payload = jwt.verify(token, JWT_SECRET);
    req.user = payload;
    next();
  }catch(e){
    return res.status(401).json({ error: 'Invalid token' });
  }
}

async function adminOnly(req, res, next){
  if(req.user && req.user.role === 'admin') return next();
  return res.status(403).json({ error: 'Admin only' });
}

// register/login
app.post('/api/auth/register', async (req,res)=>{
  try{
    const { username, password, role } = req.body;
    if(!username || !password) return res.status(400).json({ error: 'Missing fields' });
    const hashed = await bcrypt.hash(password, 10);
    const [result] = await pool.query('INSERT INTO users (username,password,role) VALUES (?,?,?)', [username, hashed, role || 'staff']);
    const [rows] = await pool.query('SELECT id,username,role FROM users WHERE id = ?', [result.insertId]);
    const user = rows[0];
    const token = generateToken(user);
    res.json({ user, token });
  }catch(e){
    if(e.code === 'ER_DUP_ENTRY') return res.status(400).json({ error: 'Username taken' });
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

app.post('/api/auth/login', async (req,res)=>{
  try{
    const { username, password } = req.body;
    if(!username || !password) return res.status(400).json({ error: 'Missing fields' });
    const [rows] = await pool.query('SELECT * FROM users WHERE username = ?', [username]);
    const user = rows[0];
    if(!user) return res.status(400).json({ error: 'Invalid credentials' });
    const ok = await bcrypt.compare(password, user.password);
    if(!ok) return res.status(400).json({ error: 'Invalid credentials' });
    const token = generateToken(user);
    res.json({ user: { id: user.id, username: user.username, role: user.role }, token });
  }catch(e){
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

// Orders CRUD
app.get('/api/orders', authenticate, async (req,res)=>{
  try{
    const { status, q, sortBy='created_at', order='DESC', page=1, perPage=20 } = req.query;
    const offset = (Number(page)-1)*Number(perPage);
    let where = 'WHERE 1=1';
    const params = [];
    if(status){ where += ' AND order_status = ?'; params.push(status); }
    if(q){ where += ' AND (order_id LIKE ? OR customer_name LIKE ? OR product_ordered LIKE ?)'; params.push('%'+q+'%','%'+q+'%','%'+q+'%'); }
    const [rows] = await pool.query(`SELECT * FROM orders ${where} ORDER BY ${mysql.escapeId(sortBy)} ${order} LIMIT ? OFFSET ?`, [...params, Number(perPage), offset]);
    res.json(rows);
  }catch(e){
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

app.post('/api/orders', authenticate, async (req,res)=>{
  try{
    const { order_id, customer_name, product_ordered, quantity, order_date, order_status, total_price } = req.body;
    if(!order_id || !customer_name || !product_ordered || !quantity || !order_date) return res.status(400).json({ error: 'Missing fields' });
    const [result] = await pool.query('INSERT INTO orders (order_id,customer_name,product_ordered,quantity,order_date,order_status,total_price) VALUES (?,?,?,?,?,?,?)',
      [order_id, customer_name, product_ordered, quantity, order_date, order_status || 'Pending', total_price || 0]);
    const [rows] = await pool.query('SELECT * FROM orders WHERE id = ?', [result.insertId]);
    res.status(201).json(rows[0]);
  }catch(e){
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

app.put('/api/orders/:id', authenticate, async (req,res)=>{
  try{
    const id = req.params.id;
    const fields = [];
    const params = [];
    for(const key of ['order_id','customer_name','product_ordered','quantity','order_date','order_status','total_price']){
      if(req.body[key] !== undefined){ fields.push(`${key} = ?`); params.push(req.body[key]); }
    }
    if(fields.length===0) return res.status(400).json({ error: 'No fields to update' });
    params.push(id);
    await pool.query(`UPDATE orders SET ${fields.join(', ')} WHERE id = ?`, params);
    const [rows] = await pool.query('SELECT * FROM orders WHERE id = ?', [id]);
    res.json(rows[0]);
  }catch(e){
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

app.delete('/api/orders/:id', authenticate, adminOnly, async (req,res)=>{
  try{
    const id = req.params.id;
    await pool.query('DELETE FROM orders WHERE id = ?', [id]);
    res.json({ success: true });
  }catch(e){
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

// Stats endpoint 
app.get('/api/stats/overview', authenticate, async (req,res)=>{
  try{
    const [totalRows] = await pool.query("SELECT COUNT(*) as total FROM orders");
    const [byStatusRows] = await pool.query("SELECT order_status, COUNT(*) as count FROM orders GROUP BY order_status");
    const [topProductsRows] = await pool.query("SELECT product_ordered, COUNT(*) as count FROM orders GROUP BY product_ordered ORDER BY count DESC LIMIT 5");
    const [ordersRows] = await pool.query("SELECT * FROM orders ORDER BY order_date DESC");

    res.json({
      total: totalRows[0].total,
      byStatus: byStatusRows,
      topProducts: topProductsRows,
      orders: ordersRows
    });
  }catch(e){
    console.error(e);
    res.status(500).json({ error: 'Server error' });
  }
});

const PORT = process.env.PORT || 5000;
app.listen(PORT, async ()=>{
  try{ await initDb(); }catch(e){ console.error('DB init error', e.message); }
  console.log('Advanced backend running on', PORT);
});
