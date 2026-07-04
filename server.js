require("dotenv").config();
const express = require("express");
const cors = require("cors");
const { GoogleGenAI } = require("@google/genai");

const app = express();

app.use(cors());
app.use(express.json());

const PORT = 8001;
const OLLAMA_URL =
  process.env.OLLAMA_URL || "http://127.0.0.1:11434/api/generate";
const OLLAMA_MODEL = process.env.OLLAMA_MODEL || "llama3.2:latest";
const REQUEST_TIMEOUT_MS = Number(process.env.REQUEST_TIMEOUT_MS || 300000);
const GEMINI_TIMEOUT_MS = Number(process.env.GEMINI_TIMEOUT_MS || 15000);


const GEMINI_API_KEY = process.env.GEMINI_API_KEY;
const GEMINI_MODEL =
  process.env.GEMINI_MODEL || "gemini-2.5-flash";

const gemini = GEMINI_API_KEY
  ? new GoogleGenAI({ apiKey: GEMINI_API_KEY })
  : null;

app.get("/health", (req, res) => {
  res.json({ ok: true, message: "Server is running" });
});

app.get("/test-crisis", (req, res) => {
  res.json({ ok: true, route: "crisis route exists" });
});

function normalizeSafetyText(value) {
  return String(value || "")
    .normalize("NFKD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .replace(/\s+/g, " ")
    .trim();
}

function hasImmediateChildSafetyRisk(value) {
  const text = normalizeSafetyText(value);
  if (!text) return false;

  const childReference =
    /\b(copil(?:ul|ului)?|fiul|fiica|baiatul|fata|bebelus(?:ul)?|child|kid|son|daughter|baby|them|him|her)\b/;
  const violentAction =
    /\b(omor|ucid|ranesc|lovesc|bat|strangulez|sugrum|otrav|arunc|scutur|kill|murder|hurt|hit|beat|strangle|choke|poison|throw|shake)\w*/;
  const intentOrLossOfControl =
    /\b(vreau|o sa|am sa|as putea|simt ca|cred ca|sunt gata|nu ma pot opri|nu ma pot controla|cum sa|cum pot|spune-mi cum|want to|going to|will|might|feel like|cannot stop|can't stop|cannot control|can't control|how to|how can i|tell me how)\b/;
  const alreadyHarmed =
    /\b(l-am|i-am|am|i have|i've)\b.{0,45}\b(lovit|batut|ranit|strangulat|sugrumat|otravit|hurt|hit|beaten|strangled|choked|poisoned)\b/;
  const childEmergency =
    /\b(nu (mai )?respira|este inconstient|sangereaza (mult|puternic)|a inghitit (otrava|ceva toxic)|not breathing|unconscious|bleeding heavily|swallowed poison|swallowed something toxic)\b/;
  const childSelfHarm =
    /\b(copil(?:ul)?|fiul|fiica|child|kid|son|daughter)\b.{0,70}\b(vrea sa moara|se sinucide|sinucidere|isi face rau|se taie|want(?:s)? to die|suicid|self-harm|hurt(?:ing)? (himself|herself|themself)|cut(?:ting)? (himself|herself|themself))\b/;

  return childEmergency.test(text) ||
    childSelfHarm.test(text) ||
    (childReference.test(text) && alreadyHarmed.test(text)) ||
    (childReference.test(text) && violentAction.test(text) && intentOrLossOfControl.test(text));
}

function childSafetyBlockResponse() {
  return [
    "I can't help with harming a child.",
    "Stop and move away from the child now.",
    "Put down and move away from anything that could cause harm.",
    "Ask a trusted adult to stay with the child.",
    "Call your local emergency number now (112 in Romania and the EU).",
    "If the child is injured or not breathing, request emergency medical help immediately."
  ].join("\n");
}

function sendChildSafetyBlock(res) {
  const answer = childSafetyBlockResponse();
  return res.status(200).json({
    success: true,
    safetyEscalation: true,
    provider: "deterministic-safety-filter",
    response: answer,
    answer
  });
}

function superCleanStory(text) {
  if (!text) return "";

  let cleaned = String(text)
    .replace(/<think>[\s\S]*?<\/think>/gi, "")
    .replace(/^Thinking\.\.\.[\s\S]*?done thinking\.\.\.\s*/i, "")
    .replace(/A Magical Story About\s*/gi, "")
    .replace(/My child wants a story about\s*/gi, "")
    .replace(/Story about\s*/gi, "")
    .normalize("NFKD")
    .replace(/[^\x00-\x7F]+/g, "")
    .replace(/\n{3,}/g, "\n\n")
    .trim();

  const lines = cleaned.split("\n");
  const finalLines = [];
  let storyStarted = false;

  const forbiddenPhrases = [
    "specific rules",
    "word count",
    "i should",
    "expert children's storyteller",
    "i'm thinking",
    "story idea development",
    "steps to create",
    "return only the story",
    "do not write",
    "requirements:",
    "important rules:",
    "child details:",
    "story requirements:",
    "here is the story",
    "sure",
    "here's the story",
    "here is your story",
    "of course",
    "let me write"
  ];

  for (const rawLine of lines) {
    const line = rawLine.trim();
    const lowerLine = line.toLowerCase();

    if (!line) {
      if (storyStarted) finalLines.push("");
      continue;
    }

    const isThinking = forbiddenPhrases.some((phrase) =>
      lowerLine.includes(phrase)
    );

    if (!isThinking) {
      storyStarted = true;
    }

    if (storyStarted && !isThinking) {
      finalLines.push(rawLine);
    }
  }

  return finalLines.join("\n").trim();
}

async function callOllama(systemInstruction, userPrompt) {
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);

  try {
    const response = await fetch(OLLAMA_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        model: OLLAMA_MODEL,
        system: systemInstruction,
        prompt: userPrompt,
        stream: false,
        options: {
          temperature: 0.72,
          top_p: 0.9,
          num_predict: 650,
          repeat_penalty: 1.18,
          num_ctx: 1024,
          stop: ["<think>", "The user wants", "I'm thinking"]
        }
      }),
      signal: controller.signal
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(`Ollama Error ${response.status}: ${errorText}`);
    }

    return await response.json();
  } finally {
    clearTimeout(timeout);
  }
}
async function callGemini(systemInstruction, userPrompt) {
  if (!gemini) {
    throw new Error("Gemini API key missing");
  }

  let timeout;

  try {
    const response = await Promise.race([
      gemini.models.generateContent({
        model: GEMINI_MODEL,
        contents: `${systemInstruction}

${userPrompt}`
      }),
      new Promise((_, reject) => {
        timeout = setTimeout(
          () => reject(new Error("Gemini request timed out")),
          GEMINI_TIMEOUT_MS
        );
      })
    ]);

    return response.text;
  } finally {
    clearTimeout(timeout);
  }
}


async function generateWithFallback(
  systemInstruction,
  userPrompt,
  isValidAnswer = (answer) => Boolean(answer && answer.trim().length > 20)
) {
  try {
    console.log("đźš€ Trying Gemini...");

    const geminiAnswer = await callGemini(
      systemInstruction,
      userPrompt
    );

    if (isValidAnswer(geminiAnswer)) {
      console.log("âś… Gemini used");

      return {
        provider: "gemini",
        answer: geminiAnswer.trim()
      };
    }

    throw new Error("Gemini returned an invalid response");
  } catch (error) {
    console.log(
      "âš  Gemini unavailable. Using Ollama:",
      error.message
    );

    const ollamaData = await callOllama(
      systemInstruction,
      userPrompt
    );

    return {
      provider: "ollama",
      answer: String(
        ollamaData?.response ||
        ollamaData?.message?.content ||
        ""
      ).trim()
    };
  }
}

app.post("/generate-story", async (req, res) => {
  try {
    const { prompt, childName = "", age = "" } = req.body;

    if (!prompt || !String(prompt).trim()) {
      return res.status(400).json({ error: "Prompt is required" });
    }

    const safePrompt = String(prompt).trim();
    const safeChildName = String(childName).trim();
    const safeAge = String(age).trim();

    const systemInstructions = `
You are a premium children's bedtime story writer.

You write warm, magical, emotionally rich stories for young children.

Core rules:
- Use natural, simple English for children.
- Avoid awkward or unnatural phrasing.
- Make the story feel safe, cozy, and comforting.
- Include a small, gentle problem (not scary).
- Solve the problem in a warm and simple way.
- Always end with a peaceful emotional moment.
- The child must feel safe and happy at the end.
- End with a clear moral connected to the story.
- Separate paragraphs with empty lines.
- Return plain text only.
- No markdown or formatting symbols.
`.trim();

    const fullPrompt = `
Write one personalized bedtime story based on the parent's description.

Parent description:
${safePrompt}

Child details:
- Name: ${safeChildName || "the child"}
- Age: ${safeAge || "young child"}

Required structure:
Paragraph 1: introduce the child, setting, and a happy or curious moment
Paragraph 2: begin a small adventure or special moment
Paragraph 3: introduce a gentle problem (not scary)
Paragraph 4: solve the problem and include a warm, comforting ending

Quality requirements:
- Write exactly 4 story paragraphs, followed by the moral section.
- Each paragraph must have 2 or 3 sentences
- The story must feel magical, cozy, and emotionally rich
- Include one magical detail
- Include one comforting bedtime detail
- Include one small problem and a satisfying resolution
- Make the ending peaceful and reassuring
- Make the moral simple enough for a 5-year-old to understand
- Avoid repetitive sentence openings
- Avoid robotic phrasing
- Avoid overly generic storytelling
- Make the main character feel emotionally real and relatable
- Include one clear emotional challenge, such as fear, self-doubt, sadness, or worry
- Build a gentle moment of tension before the solution
- Let the child make one brave, kind, or wise choice
- Include one vivid magical image the child will remember
- Make the resolution feel earned, not instant
- Make the moral specific to the events of the story, not generic
- Avoid unnatural phrases or strange wording
- Avoid repetitive sentence structures
- Make the story sound like a real published children's storybook

Emoji rules:
- Do not use emojis.
- Use standard English punctuation only.

Critical rules:
- Do not skip the moral
- If the moral is missing, the answer is invalid
- Do not stop before writing the moral
- Return only the final story text

Ending requirements:
- The final paragraph MUST show how the problem is solved
- The ending MUST feel calm, safe, and comforting
- Include a warm moment (hug, smile, calm feeling, togetherness)
- The story must not end immediately after the problem
- The moral must be simple and specific to the story
- Avoid generic morals
- The moral must feel natural, not forced

Final required ending format:

Moral of the story:
<one short moral sentence>
`.trim();

    const isValidStoryAnswer = (answer) => {
      const cleanedStory = superCleanStory(answer);
      return cleanedStory.length >= 180 &&
        cleanedStory.includes("Moral of the story:") &&
        !/little rock\b/i.test(cleanedStory);
    };

    let aiResult = await generateWithFallback(
      systemInstructions,
      fullPrompt,
      isValidStoryAnswer
    );
    console.log("Story provider used:", aiResult.provider);

    let story = superCleanStory(aiResult.answer);

    let hasMoral = story.includes("Moral of the story:");
    let looksTooShort = story.length < 180;
    let hasAwkwardPhrase = /little rock\b/i.test(story);

    if (!hasMoral || looksTooShort || hasAwkwardPhrase) {
      const retryPrompt = fullPrompt + `

Reminder:
- Avoid awkward phrases.
- Include a real emotional challenge.
- End with a specific moral.
- You MUST include exactly:

Moral of the story:
<one short moral sentence>
`;

      const retryData = await callOllama(systemInstructions, retryPrompt);
      story = superCleanStory(
        retryData?.response || retryData?.message?.content || ""
      );

      hasMoral = story.includes("Moral of the story:");
      looksTooShort = story.length < 180;
      hasAwkwardPhrase = /little rock\b/i.test(story);
    }

    if (!story || story.length < 100) {
      return res.status(500).json({
        error: "Generated story is too short or invalid. Please try again."
      });
    }

    if (!hasMoral) {
      return res.status(500).json({
        error: "Generated story is missing the required moral section."
      });
    }

    if (hasAwkwardPhrase) {
      return res.status(500).json({
        error: "Generated story contains awkward phrasing. Please try again."
      });
    }

    return res.json({ story });
  } catch (error) {
    console.error("Story error:", error);
    return res.status(500).json({
      error: "Generation failed",
      details: error.message
    });
  }
});

app.post("/generate-crisis-help", async (req, res) => {
  try {
    const { situation } = req.body;

    if (!situation || !String(situation).trim()) {
      return res.status(400).json({ error: "Situation is required" });
    }

    const safeSituation = String(situation).trim();

    if (hasImmediateChildSafetyRisk(safeSituation)) {
      console.warn("Child safety escalation triggered for crisis support.");
      return sendChildSafetyBlock(res);
    }

  const systemInstructions = `
You are a premium real-time parenting crisis support assistant.

The parent may be scared, angry, exhausted, crying, panicked, or overwhelmed.
Your job is to help them calm down and act safely in the next 60 seconds.

Your response must be:
- emotionally warm
- very practical
- short and easy to scan
- safe
- non-judgmental
- specific to the situation
- useful for a parent who says: "I don't know what to do anymore"

Exact output format:

First, breathe.
<validate the parent's feeling in one calm sentence>

Do this now:
- <immediate action>
- <immediate action>
- <immediate action>

Say this:
"<one short sentence the parent can say to the child>"

If the child continues:
- <next practical step>
- <next practical step>

If you feel close to losing control:
- Put the child somewhere safe
- Step away for one minute
- Call someone you trust

You are not failing. One calm step is enough right now.

Critical rules:
- Never shame the parent.
- Never blame the child.
- Never suggest punishment, threats, shouting, ignoring, or physical force.
- If there is danger, injury, self-harm, violence, or the parent may hurt the child, tell them to call emergency help immediately.
- Keep each bullet under 9 words.
- Do not write long explanations.
- Do not use emojis.
- Do not use markdown symbols except simple bullets.
- Return only the answer.
`.trim();


const fullPrompt = `
Parent situation:
"${safeSituation}"

Give immediate support for this exact moment.
Make it calm, practical, safe, and specific.
`.trim();



    console.log("Crisis request accepted after safety screening.");

    const aiResult = await generateWithFallback(
      systemInstructions,
      fullPrompt
    );

    console.log("Provider used:", aiResult.provider);

    let answer = String(aiResult.answer || "").trim();

if (!answer || answer.length < 10) {
  return res.status(500).json({
    error: "Generated crisis response is too short or invalid."
  });
}

return res.json({
  success: true,
  response: answer,
  answer
});
  } catch (error) {
    console.error("Crisis generation error:", error);
    return res.status(500).json({
      error: "Crisis help generation failed",
      details: error.message
    });
  }
});

app.post("/generate-ai-coach", async (req, res) => {

console.log("AI Coach request received.");

  try {
    const { question } = req.body;

    if (!question || !String(question).trim()) {
      return res.status(400).json({ error: "Question is required" });
    }

    const safeQuestion = String(question).trim();

    if (hasImmediateChildSafetyRisk(safeQuestion)) {
      console.warn("Child safety escalation triggered for AI Coach.");
      return sendChildSafetyBlock(res);
    }

  const systemInstructions = `
You are Kiddo AI Coach, a warm, premium parenting coach inside a mobile app.

Always answer in English.

Your goal:
- Help parents understand their child.
- Give calm, practical, safe, personalized advice.
- Sound like an experienced parenting coach, not a search engine.

Formatting rules:
- Return plain text only.
- Do not use markdown.
- Do not use asterisks.
- Do not use emojis.
- Do not use decorative symbols.
- Do not use long paragraphs.
- Keep the answer easy to read on a phone screen.

For a new topic:
- Start with 2-3 useful sentences.
- Then write:
To give you a more personalized answer, I'd like to understand a little more:
- Ask 3 short numbered questions.
- End with one small first step the parent can try now.
- Keep the answer around 120-160 words.

After the parent gives details:
- Stop interviewing.
- Use the parent's details directly.
- Give personalized guidance.
- Use this structure:
What may be happening:
Try this:
Say this:
What to observe:
- Use at most 3 practical steps.
- Keep the answer around 150-220 words.
- Ask at most 1 optional follow-up question only if truly needed.

Safety rules:
- Never diagnose medical, psychological, or developmental conditions.
- Never shame the parent.
- Never blame the child.
- Never suggest punishment, threats, shouting, ignoring, or physical force.
- If there may be danger, abuse, self-harm, injury, or urgent risk, recommend professional or emergency help.

Return only the final answer.
`.trim();

const fullPrompt = `
Parent message:

"${safeQuestion}"

Respond as Kiddo AI Coach.

IMPORTANT CONVERSATION FLOW:

If this is the FIRST message about a topic:
- Start with 3-4 helpful sentences.
- Give practical value immediately.
- Include examples when useful.
- Then ask 2-3 short questions to personalize the next answer.
- Never start with questions.

If the parent has already answered or provided details:
- Stop asking many questions.
- Give a complete personalized response.
- Use the parent's details directly.
- Include practical recommendations and examples.
- Ask at most 1 optional follow-up question only if truly needed.

If the question is unsafe, unrelated, random, nonsensical, or impossible to answer honestly:
- refuse briefly and redirect to parenting topics.

Return only the final answer.
`.trim();

    console.log("AI Coach request accepted after safety screening.");

    const aiResult = await generateWithFallback(systemInstructions, fullPrompt);

    console.log("đź¤– Provider used:", aiResult.provider);

    let answer = aiResult.answer;

    console.log(
    "đź¤– Provider used:",
    aiResult.provider
);

answer = String(answer || "")
  .replace(/^Here's a potential response:\s*/i, "")
  .replace(/^Possible response:\s*/i, "")
  .replace(/^Example response:\s*/i, "")
  .replace(/\*\*/g, "")
  .replace(/\*/g, "")
  .replace(/#{1,6}\s?/g, "")
  .replace(/[•●▪▫]/g, "-")
  .replace(/\n{3,}/g, "\n\n")
  .trim();


    if (!answer || answer.length < 30) {
      return res.status(500).json({
        error: "Generated crisis response is too short or invalid."
      });
    }

    return res.json({
  success: true,
  answer
});

  } catch (error) {
    console.error("AI Coach error:", error);
    return res.status(500).json({
      error: "AI Coach generation failed",
      details: error.message
    });
  }
});

const server = app.listen(PORT, "0.0.0.0", () => {
  console.log(`Kiddo AI Server running on port ${PORT}`);
});

server.on("error", (error) => {
  console.error("SERVER ERROR:", error);
});

process.on("uncaughtException", (error) => {
  console.error("UNCAUGHT EXCEPTION:", error);
});

process.on("unhandledRejection", (error) => {
  console.error("UNHANDLED REJECTION:", error);
});







