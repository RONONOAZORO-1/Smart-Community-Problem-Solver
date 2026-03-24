const express = require("express");
const router = express.Router();
const complaintController = require("../controllers/complaintController");

router.post("/add", complaintController.addComplaint);
router.get("/all", complaintController.getComplaints);

module.exports = router;