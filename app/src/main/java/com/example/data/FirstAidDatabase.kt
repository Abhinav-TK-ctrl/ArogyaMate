package com.example.data

data class FirstAidItem(
    val title: String,
    val category: String, // "Injuries" | "Bites" | "Extreme Weather" | "General"
    val description: String,
    val symptoms: List<String>,
    val steps: List<String>,
    val warnings: List<String>
)

object FirstAidData {
    val items = listOf(
        FirstAidItem(
            title = "Snake Bite Care",
            category = "Bites",
            description = "Crucial steps for snake bites while waiting for professional medical assistance. In rural areas, keeping the patient calm and immobilized is key.",
            symptoms = listOf(
                "Two puncture wounds at the bite site",
                "Severe swelling and burning pain",
                "Difficulty breathing or swallowing",
                "Nausea, vomiting, or rapid heart rate"
            ),
            steps = listOf(
                "Call for emergency transport immediately.",
                "Keep the bitten limb still and positioned at or below the heart level to slow venom spread.",
                "Remove any tight clothing, rings, or jewelry near the bite before swelling starts.",
                "Clean the wound gently with water, but do not flush with high pressure.",
                "Wrap a clean bandage firmly (but not too tight, do not stop blood flow) around the entire limb.",
                "Keep the patient completely calm. Rest and lack of movement slows venom circulation."
            ),
            warnings = listOf(
                "DO NOT cut the wound or try to suck out the venom.",
                "DO NOT apply ice or submerge the wound in water.",
                "DO NOT apply a tight tourniquet (blocking arterial flow).",
                "DO NOT give the victim alcohol, caffeine, or pain medicines."
            )
        ),
        FirstAidItem(
            title = "Heat Stroke Treatment",
            category = "Extreme Weather",
            description = "A life-threatening emergency caused by prolonged exposure to high temperatures. Immediate cooling is required.",
            symptoms = listOf(
                "Extremely high body temperature (above 103°F / 39.4°C)",
                "Hot, red, dry, or damp skin (no sweating)",
                "Fast, strong pulse",
                "Dizziness, confusion, headache, or fainting"
            ),
            steps = listOf(
                "Move the person to a cool, shaded, or air-conditioned space immediately.",
                "Call emergency medical services right away.",
                "Cool the person down fast: spray with cool water, fan them, or apply wet cold towels to the head, neck, armpits, and groin.",
                "If conscious and able to swallow, offer small sips of cool water or an electrolyte drink."
            ),
            warnings = listOf(
                "DO NOT give them aspirin or acetaminophen (they do not help heat stroke and can be harmful).",
                "DO NOT give drinks containing caffeine or alcohol.",
                "DO NOT leave the person unattended."
            )
        ),
        FirstAidItem(
            title = "Dehydration & Diarrhea",
            category = "General",
            description = "A common and dangerous condition in rural communities, especially for children. Focus on rehydration using Oral Rehydration Salts (ORS).",
            symptoms = listOf(
                "Extreme thirst and dry mouth",
                "Dark-colored urine or very little urination",
                "Sunken eyes or skin that does not snap back when pinched",
                "Dizziness, fatigue, or confusion"
            ),
            steps = listOf(
                "Prepare ORS (Oral Rehydration Salts): Dissolve 1 packet of ORS in 1 Liter of clean water.",
                "If ORS is unavailable, make a Home Salt-Sugar Solution: Mix 6 level teaspoons of sugar and 1/2 level teaspoon of salt in 1 Liter of clean, boiled water.",
                "Give the patient frequent small sips of this solution throughout the day. Do not gulp.",
                "Continue breastfeeding infants and feeding normal digestible foods to children."
            ),
            warnings = listOf(
                "DO NOT use untreated or dirty water to mix rehydration solutions.",
                "DO NOT give solid, heavy, spicy, or extremely oily foods.",
                "Seek hospital care if vomiting is persistent or blood is detected in stool."
            )
        ),
        FirstAidItem(
            title = "Severe Burns",
            category = "Injuries",
            description = "First-aid measures for second and third-degree burns to prevent infection and deeper tissue damage.",
            symptoms = listOf(
                "Blisters or open weeping skin",
                "Charred, white, or dark brown patches",
                "Severe swelling and intense pain (or absence of pain in deep burns)"
            ),
            steps = listOf(
                "Immediately protect the burned person from further harm (put out fire, turn off power).",
                "Cool the burn with cool (not ice cold) running tap water for 10 to 20 minutes.",
                "Remove rings or other tight items gently before swelling begins.",
                "Cover the burn loosely with a sterile, non-stick bandage or a clean plastic wrap.",
                "Elevate the burned area if possible to reduce swelling."
            ),
            warnings = listOf(
                "DO NOT apply ice, ice water, butter, grease, oils, or toothpaste to the burn.",
                "DO NOT pop or break blisters.",
                "DO NOT remove burned clothing that is stuck to the skin."
            )
        ),
        FirstAidItem(
            title = "Choking First Aid (Heimlich)",
            category = "General",
            description = "Emergency maneuver to clear an airway obstruction in adults and children over one year old.",
            symptoms = listOf(
                "Inability to speak, cry, or cough effectively",
                "Clutching the throat (the universal sign of choking)",
                "Skin, lips, or nails turning blue/grey"
            ),
            steps = listOf(
                "Stand behind the person, wrap your arms around their waist.",
                "Make a fist with one hand. Place the thumb side of your fist slightly above the navel, well below the breastbone.",
                "Grasp your fist with your other hand.",
                "Perform quick, upward, and inward thrusts into the abdomen.",
                "Repeat thrusts until the object is expelled or the person becomes unconscious (if unconscious, begin CPR)."
            ),
            warnings = listOf(
                "DO NOT attempt a blind finger sweep inside the throat as you might push the object deeper.",
                "Seek medical attention even if the object is successfully removed to check for internal injuries."
            )
        )
    )
}
