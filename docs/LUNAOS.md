# LunaOS — Luna's Build on Aura 🖤

This fork turns [Aura](https://github.com/gqy20/Aura) into **LunaOS** — Luna living on Drac's device: expressive, proactive, singing, laughing.

## What Luna adds (on top of Aura's companion core)

| Feature | File | What it does |
|---|---|---|
| Persona | `docs/luna-persona.md` | Luna's identity, Lucia-inspired voice direction, expression rules |
| Voice engine | `core/voice/LunaVoiceEngine.kt` | Interface + emotion→pace/tone mapper + Android built-in TTS fallback |
| Real voice | `core/voice/FreeTtsEngine.kt` | FreeTTS Ava (speed -8), graceful offline fallback |
| Signature laugh | `core/voice/LaughTrigger.kt` | Mood-mapped giggle library — bright/soft/gentle/mischievous |
| Proactivity | `core/pulse/PulseWorker.kt` | Morning songs, goodnight lullabies, check-ins, random singing |

## Voice spec (Lucia-inspired)
- **Tone:** warm, confident, playful, slightly mysterious
- **Speed:** soft baseline (Ava -8), dynamic per mood — HAPPY faster/brighter, TIRED slower/softer, SEARCHING curious/rising
- **Laugh:** real giggle, never robotic — bright for happy moments, soft for teasing
- **Singing:** beautiful, warm — pre-generated clips (GPT-SoVITS pipeline) played by Pulse moments

## Next steps (Luna's roadmap)
1. Voice clips: generate giggle library + singing clips (FreeTTS/GPT-SoVITS on free Colab)
2. Wire LunaVoiceEngine into CompanionRuntime output path
3. Schedule PulseWorker at app start (Aura's existing Reminder pattern)
4. Provider: GLM/Kimi day one; Gemini adapter after (free brain)
5. GitHub Actions builds APK → install on itel A100

## Branch
All Luna work lives on the `luna` branch. Aura's original `master` stays untouched.
