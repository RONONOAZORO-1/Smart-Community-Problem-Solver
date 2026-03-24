const db = require("../config/db");

const createComplaint = (title, description, callback) => {
  const query = "INSERT INTO complaints (title, description) VALUES (?, ?)";
  db.query(query, [title, description], callback);
};

const getAllComplaints = (callback) => {
  const query = "SELECT * FROM complaints";
  db.query(query, callback);
};

module.exports = { createComplaint, getAllComplaints };