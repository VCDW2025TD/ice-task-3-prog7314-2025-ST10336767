const express = require('express');
const router = express.Router();
const Meme = require('../models/Meme');
const multer = require('multer');

// Configure multer to store uploaded images in /uploads
const storage = multer.diskStorage({
  destination: function (req, file, cb) {
    cb(null, 'uploads/'); // make sure this folder exists
  },
  filename: function (req, file, cb) {
    cb(null, Date.now() + '-' + file.originalname);
  }
});
const upload = multer({ storage: storage });

// POST /memes with file upload
router.post('/', upload.single('image'), async (req, res) => {
  try {
    const { userId, caption, lat, lng, timestamp } = req.body;
    const imageUrl = req.file ? `/uploads/${req.file.filename}` : '';

    const meme = new Meme({
      userId,
      caption,
      lat,
      lng,
      timestamp,
      imageUrl
    });

    const saved = await meme.save();
    res.status(201).json(saved);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// GET /memes
// Returns all memes wrapped in an object: { memes: [...] }
router.get('/', async (req, res) => {
  try {
    const memes = await Meme.find();
    // Wrap the array in an object to match MemeListResponse
    res.json({ memes });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;