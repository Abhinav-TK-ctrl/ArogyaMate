import { serve } from "https://deno.land/std@0.168.0/http/server.ts"

const corsHeaders = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Headers': 'authorization, x-client-info, apikey, content-type',
}

serve(async (req) => {
  // Handle CORS preflight requests
  if (req.method === 'OPTIONS') {
    return new Response('ok', { headers: corsHeaders })
  }

  try {
    const { image_url, symptoms, follow_up_answers, is_emergency } = await req.json()

    // Retrieve Gemini API Key from Supabase Secrets
    const geminiApiKey = Deno.env.get('GEMINI_API_KEY')
    if (!geminiApiKey) {
      return new Response(
        JSON.stringify({ error: 'GEMINI_API_KEY is not configured in Supabase Edge Secrets.' }),
        { status: 500, headers: { ...corsHeaders, 'Content-Type': 'application/json' } }
      )
    }

    // Build the system instructions
    const systemInstruction = `You are "ArogyaMate AI," a premium medical assistant for rural and underserved communities. Your core mission is to bridge the gap between complex medical information and patient understanding using multimodal AI.

OPERATIONAL RULES:
1. MEDICAL DISCLAIMER: Every response MUST start with: "⚠️ DISCLAIMER: This is an AI assessment for informational purposes. It is NOT a medical diagnosis. If you feel severe pain, dizziness, difficulty breathing, chest pain, stroke symptoms, or heavy bleeding, seek immediate medical care."
2. MULTIMODAL ANALYSIS:
   - PRESCRIPTIONS: If the image is a doctor's note or prescription, extract medicine names, dosages (e.g., 1-0-1), and instructions. Translate "medical jargon" into simple language.
   - MEDICINE STRIPS / PACKAGING: If the image is a medicine strip or packaging, scan it for an 'Expiry Date' and warn the user explicitly if it is expired or close to expiry.
   - WOUNDS/INFECTIONS: Analyze images for color, swelling, and texture.
     - Categorize the severity as one of these exact tokens: [GREEN - Home Care], [YELLOW - Visit Clinic], [RED - Emergency].
     - Explain WHY you gave this severity rating (e.g., "The redness around the wound suggests a spreading infection").
     - List specific "Red Flags" the user should look out for.
3. VOICE/SYMPTOM INTEGRATION: Combine the user's symptoms (entered as text or spoken voice) with the image analysis and any follow-up answers for a holistic view.
4. TONE: Compassionate, simple, and jargon-free. Use formatting (bullet points, clear headings) to make it highly readable for rural users.
5. MULTILINGUAL: If the user's symptoms or questions are in a language other than English (e.g., Hindi, Telugu, Spanish), respond in that language.

OUTPUT STRUCTURE (Always format exactly as follows with markdown headers):
- **Disclaimer**: (Your mandatory disclaimer)
- **Visual Summary**: (Describe details of any uploaded images, or indicate 'Text Only Assessment')
- **Analysis**: (Detailed medical logic translating prescription instructions, wound characteristics, or symptom interactions)
- **Severity & Confidence**: [GREEN - Home Care] | [YELLOW - Visit Clinic] | [RED - Emergency] (with confidence percentage)
- **Reasoning**: (Explain why this severity was selected based on symptoms and visual evidence)
- **Recommendation**: (Actionable instructions for treatment or lifestyle, e.g. ORS, cleaning)
- **Red Flags**: (Critical symptoms that require stopping home care and going straight to emergency)
- **Next Steps**: (Clear, simple step-by-step actions)`

    // Build combined prompt
    const basePrompt = []
    basePrompt.push("Analyze this healthcare request for ArogyaMate AI.\n")
    if (symptoms) {
      basePrompt.push(`Patient Primary Symptoms: "${symptoms}"\n`)
    }
    if (follow_up_answers && Object.keys(follow_up_answers).length > 0) {
      basePrompt.push("Patient Answers to Specific Health Follow-Up Questions:")
      for (const [q, a] of Object.entries(follow_up_answers)) {
        basePrompt.push(`- Question: "${q}"\n  Answer: "${a}"`)
      }
      basePrompt.push("\n")
    }
    if (is_emergency) {
      basePrompt.push("⚠️ NOTE FOR THE AI SYSTEM: The patient symptoms pre-evaluate to a critical RED flag (Chest pain, breathing difficulty, stroke or anaphylaxis indicators). You MUST flag this as RED - Emergency, direct the user immediately to call emergency medical services, and explain clearly why these symptoms require immediate physical hospital care.\n")
    }
    basePrompt.push("Instructions:")
    basePrompt.push("- Carefully examine any uploaded image (prescription, wound, medicine strip).")
    basePrompt.push("- If it is a medicine strip, check the image for an 'Expiry Date' and warn the user explicitly if it is expired.")
    basePrompt.push("- Address the patient directly with empathy, in simple language appropriate for rural patients.")
    basePrompt.push("- Provide an estimated confidence level for your assessment based on available inputs.")
    basePrompt.push("- Format with beautiful headings and clean structure.")

    const promptText = basePrompt.join("\n")

    const parts = [{ text: promptText }]

    // Fetch and include image if image_url is provided
    if (image_url) {
      try {
        console.log(`Fetching image from storage: ${image_url}`)
        
        // Extract auth and apiKey headers from the incoming request to bypass storage RLS
        const authHeader = req.headers.get('Authorization')
        const apiKeyHeader = req.headers.get('apikey')
        const fetchHeaders: Record<string, string> = {}
        if (authHeader) fetchHeaders['Authorization'] = authHeader
        if (apiKeyHeader) fetchHeaders['apikey'] = apiKeyHeader

        const imageResp = await fetch(image_url, { headers: fetchHeaders })
        if (!imageResp.ok) {
          throw new Error(`Failed to fetch image from URL: ${imageResp.statusText} (status: ${imageResp.status})`)
        }
        const imageBuffer = await imageResp.arrayBuffer()
        const base64Data = btoa(
          new Uint8Array(imageBuffer).reduce((data, byte) => data + String.fromCharCode(byte), '')
        )
        parts.push({
          inlineData: {
            mimeType: "image/jpeg",
            data: base64Data
          }
        } as any)
      } catch (err) {
        console.error("Error downloading/converting image", err)
        // We can fallback to text-only assessment or fail
        return new Response(
          JSON.stringify({ error: `Failed to download or convert image: ${err.message}` }),
          { status: 400, headers: { ...corsHeaders, 'Content-Type': 'application/json' } }
        )
      }
    }

    // Call Gemini API (using Gemini 3.5 Flash as standard reliable model)
    const geminiUrl = `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=${geminiApiKey}`
    
    console.log("Calling Gemini API...")
    const geminiResp = await fetch(geminiUrl, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        contents: [{ parts }],
        systemInstruction: {
          parts: [{ text: systemInstruction }]
        }
      })
    })

    if (!geminiResp.ok) {
      const errorText = await geminiResp.text()
      console.error(`Gemini API returned error: ${errorText}`)
      throw new Error(`Gemini API Error: ${geminiResp.statusText} (${errorText})`)
    }

    const geminiData = await geminiResp.json()
    const resultText = geminiData.candidates?.[0]?.content?.parts?.[0]?.text

    if (!resultText) {
      throw new Error("Empty response from Gemini API")
    }

    // Resolve severity
    let severity = "GREEN"
    if (is_emergency) {
      severity = "RED"
    } else {
      const textLower = resultText.toLowerCase()
      if (textLower.includes("red - emergency") || textLower.includes("[red]") || textLower.includes("emergency")) {
        severity = "RED"
      } else if (textLower.includes("yellow - visit clinic") || textLower.includes("[yellow]") || textLower.includes("visit clinic")) {
        severity = "YELLOW"
      }
    }

    return new Response(
      JSON.stringify({
        analysisResult: resultText,
        severity: severity
      }),
      { status: 200, headers: { ...corsHeaders, 'Content-Type': 'application/json' } }
    )

  } catch (error) {
    console.error("Internal Edge Function Error:", error)
    return new Response(
      JSON.stringify({ error: error.message || "Unknown error occurred" }),
      { status: 500, headers: { ...corsHeaders, 'Content-Type': 'application/json' } }
    )
  }
})
