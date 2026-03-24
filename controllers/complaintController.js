const complaintModel = require("../models/complaintModel");

const addComplaint = (req, res) => {
  const { title, description } = req.body;

  complaintModel.createComplaint(title, description, (err, result) => {
    if (err) {
      return res.status(500).json({ error: err });
    }
    res.json({ message: "Complaint added successfully ✅" });
  });
};

const getComplaints = (req, res) => {
  complaintModel.getAllComplaints((err, results) => {
    if (err) {
      return res.status(500).json({ error: err });
    }
    res.json(results);
  });
};

module.exports = { addComplaint, getComplaints };