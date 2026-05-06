import express from "express";
import "dotenv/config";

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

// OpenAI Init
import OpenAI from "openai";
const client = new OpenAI();

app.post("/chat", async (req, res) => {
  try {
    const userMessage = req.body.message;

    const response = await client.responses.create({
      model: "gpt-5.5",
      input: userMessage,
    });

    const reply = response.output_text || "Sorry, I can't respond at the moment.";

    res.json({reply: reply});
  } catch (error) {
    res.json({reply: "Sorry, there was an error. Please contact the support team."});
  }
});

app.listen(3000, () => {
  console.log("Server running on port 3000");
});
