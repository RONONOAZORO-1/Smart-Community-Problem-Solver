const express = require("express");
const app = express();
require("./config/db");

app.use(express.json()); // important for JSON data

const complaintRoutes = require("./routes/complaintRoutes");
app.use("/complaints", complaintRoutes);

app.get("/", (req, res) => {
  res.send("Smart Community Backend Running 🚀");
});

app.listen(3000, () => {
  console.log("Server running on port 3000");
});