const mysql = require('mysql2/promise');
const bcrypt = require('bcrypt');
require('dotenv').config();

async function run(){
  const pool = mysql.createPool({
    host: process.env.DB_HOST || 'localhost',
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || '',
    database: process.env.DB_NAME || 'sweet_crust_pro',
    waitForConnections: true,
    connectionLimit: 10,
    queueLimit: 0
  });
  const conn = await pool.getConnection();
  try{
    const hashed = await bcrypt.hash('adminpass', 10);
    await conn.query('INSERT IGNORE INTO users (id,username,password,role) VALUES (1,?,?,?)', [ 'admin', hashed, 'admin']);
    const orders = [
      ['ORD-1001','Alice','Cake',2,'2025-10-05','Completed',120.00],
      ['ORD-1002','Bob','Bread',5,'2025-10-10','Pending',25.00],
      ['ORD-1003','Carol','Muffin',12,'2025-10-12','Completed',36.00],
      ['ORD-1004','Dave','Cookie',30,'2025-10-15','Pending',45.00]
    ];
    for(const o of orders){
      await conn.query('INSERT IGNORE INTO orders (order_id,customer_name,product_ordered,quantity,order_date,order_status,total_price) VALUES (?,?,?,?,?,?,?)', o);
    }
    console.log('Seeded admin user (username: admin, password: adminpass) and sample orders.');
  }finally{
    conn.release();
    pool.end();
  }
}
run().catch(e=>{ console.error(e); process.exit(1); });
