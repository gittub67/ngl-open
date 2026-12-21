package com.nglopen.app.data

import com.nglopen.app.model.CardTheme
import com.nglopen.app.model.GamePrompt

object PromptCatalog {
    val themes: List<CardTheme> = listOf(
        CardTheme("ngl_sunset", "NGL Sunset", 0xFFEC4899, 0xFFFB7185, 0xFFF97316),
        CardTheme("neon_violet", "Neon Violet", 0xFF7C3AED, 0xFFA855F7, 0xFFEC4899),
        CardTheme("ocean_glow", "Ocean Glow", 0xFF0284C7, 0xFF06B6D4, 0xFF10B981),
        CardTheme("midnight_gold", "Midnight", 0xFF111827, 0xFF312E81, 0xFF4F46E5),
        CardTheme("peach_fizz", "Peach Fizz", 0xFFF43F5E, 0xFFFB923C, 0xFFFACC15),
        CardTheme("emerald_mint", "Emerald", 0xFF059669, 0xFF10B981, 0xFF34D399)
    )

    val games: List<GamePrompt> = listOf(
        GamePrompt(
            id = "ask-me-anything",
            title = "send me anonymous messages!",
            emoji = "💬",
            badge = "Classic",
            sampleQuestions = listOf(
                "what's something you've never told anyone?",
                "who do you text the most?",
                "what's your honest first impression of me?",
                "are you crushing on anyone right now? 👀"
            )
        ),
        GamePrompt(
            id = "three-words",
            title = "3 words to describe me",
            emoji = "✨",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "chaotic, funny, loyal",
                "smart, chill, mysterious",
                "kind, energetic, creative"
            )
        ),
        GamePrompt(
            id = "confessions",
            title = "tell me a secret / confession",
            emoji = "🤫",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "i used to have a huge crush on you in class",
                "i stalked your stories for 2 months before saying hi",
                "i lowkey admire your confidence"
            )
        ),
        GamePrompt(
            id = "never-have-i-ever",
            title = "never have i ever...",
            emoji = "🙈",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "never have i ever lied about being busy to stay home",
                "never have i ever texted the wrong person a screenshot",
                "never have i ever stayed up till 5am scrolling"
            )
        ),
        GamePrompt(
            id = "crush",
            title = "who's your crush? (no cap)",
            emoji = "💘",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "starts with A and sits near the front 👀",
                "someone in our friend group ngl",
                "you already know who it is 😅"
            )
        ),
        GamePrompt(
            id = "hot-takes",
            title = "drop your unfiltered hot take",
            emoji = "🔥",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "pineapple on pizza is actually elite",
                "voice notes over 30 seconds should be illegal",
                "morning people are pretending"
            )
        ),
        GamePrompt(
            id = "roast-me",
            title = "roast me anonymously",
            emoji = "💀",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "your sleep schedule is a myth",
                "you say 'on my way' while still in bed",
                "your camera roll is 90% memes"
            )
        ),
        GamePrompt(
            id = "compliments",
            title = "send me an honest compliment",
            emoji = "🥹",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "you always make everyone around you laugh",
                "your style has been 10/10 lately",
                "genuinely one of the realest people i know"
            )
        ),
        GamePrompt(
            id = "truth-or-dare",
            title = "ask me truth or give me a dare",
            emoji = "🎲",
            badge = "Pro Unlocked",
            sampleQuestions = listOf(
                "truth: who was the last person you searched?",
                "dare: post your most embarrassing photo on story",
                "truth: what's your screen time today?"
            )
        )
    )

    val avatars = listOf("😎", "🔥", "✨", "👾", "🦊", "🦋", "⚡", "🌙", "🎧", "🫶")
    val platforms = listOf("Instagram", "Snapchat", "WhatsApp", "X / Twitter", "Discord")
}
