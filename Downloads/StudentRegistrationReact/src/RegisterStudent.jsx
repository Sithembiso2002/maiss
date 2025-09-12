import React, { useRef, useState } from "react";

function RegisterStudent() {
  const nameRef = useRef();
  const ageRef = useRef();
  const emailRef = useRef();
  const courseRef = useRef();

  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);

  const registerStudent = (e) => {
    e.preventDefault();

    const name = nameRef.current.value;
    const age = ageRef.current.value;
    const email = emailRef.current.value;
    const course = courseRef.current.value;

    console.log("Name:", name);
    console.log("Age:", age);
    console.log("Email:", email);
    console.log("Course:", course);

    if (!name || !age || !email || !course) {
      setMessage("All fields are required!");
      setIsError(true);
      return;
    }

    if (parseInt(age) < 18) {
      setMessage("Age must be 18 or above!");
      setIsError(true);
      return;
    }

    setMessage("Student registered successfully!");
    setIsError(false);
  };

  return (
    <div>
      <form onSubmit={registerStudent} className="form">
        <label>
          Name:
          <input type="text" ref={nameRef} />
        </label>
        <br />

        <label>
          Age:
          <input type="number" ref={ageRef} />
        </label>
        <br />

        <label>
          Email:
          <input type="email" ref={emailRef} />
        </label>
        <br />

        <label>
          Course:
          <input type="text" ref={courseRef} />
        </label>
        <br />

        <button type="submit">Register</button>
      </form>

      {message && (
        <p className={isError ? "error" : "success"}>{message}</p>
      )}
    </div>
  );
}

export default RegisterStudent;