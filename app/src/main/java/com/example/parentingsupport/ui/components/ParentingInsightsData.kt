package com.example.parentingsupport.ui.components

import java.time.LocalDate

enum class ChildAgeGroup {
    ANY,
    TODDLER,
    YOUNG_CHILD,
    OLDER_CHILD
}

data class ParentingInsightText(
    val moment: InsightMoment,
    val ageGroup: ChildAgeGroup,
    val mainText: String,
    val supportText: String,
    val smallNote: String
)

fun getChildAgeGroup(childAge: Int?): ChildAgeGroup {
    return when {
        childAge == null -> ChildAgeGroup.ANY
        childAge <= 3 -> ChildAgeGroup.TODDLER
        childAge <= 6 -> ChildAgeGroup.YOUNG_CHILD
        else -> ChildAgeGroup.OLDER_CHILD
    }
}

fun getDailyParentingInsightText(
    moment: InsightMoment,
    childAge: Int?
): ParentingInsightText {
    val ageGroup = getChildAgeGroup(childAge)

    val filtered = parentingInsights.filter {
        it.moment == moment && (it.ageGroup == ageGroup || it.ageGroup == ChildAgeGroup.ANY)
    }

    val safeList = if (filtered.isNotEmpty()) {
        filtered
    } else {
        parentingInsights.filter { it.moment == moment }
    }

    val dayOfYear = LocalDate.now().dayOfYear
    val index = dayOfYear % safeList.size

    return safeList[index]
}

val parentingInsights = listOf(

    // MORNING — ANY
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Children often absorb the emotional tone around them in the morning.",
        supportText = "A calm start can help them feel safer and more confident throughout the day.",
        smallNote = "Your calm presence can become their first anchor today."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Small morning rituals can create a strong feeling of safety.",
        supportText = "A gentle greeting, a short hug, or a predictable routine can make transitions easier.",
        smallNote = "Consistency often feels like love to a child."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Children begin the day better when they feel noticed before corrected.",
        supportText = "A warm sentence before instructions can lower resistance and build connection.",
        smallNote = "Connection first, correction second."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "A peaceful morning does not need to be perfect.",
        supportText = "Even one calm moment can help your child feel emotionally grounded.",
        smallNote = "One small reset can change the tone of the day."
    ),

    // MORNING — TODDLER
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers often need extra warmth before they can cooperate.",
        supportText = "Starting with eye contact, a soft voice, and simple choices can reduce frustration.",
        smallNote = "Soft beginnings help little bodies feel safe."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers may resist routines because transitions feel big to them.",
        supportText = "A short warning and a playful tone can make morning changes easier.",
        smallNote = "Play can turn resistance into cooperation."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers often communicate stress through behavior before words.",
        supportText = "A calm response helps them borrow your regulation while they learn their own.",
        smallNote = "They are not giving you a hard time; they are having one."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Simple choices can help toddlers feel more in control.",
        supportText = "Try offering two options, like which shirt to wear or which toy to bring.",
        smallNote = "Tiny choices can prevent big power struggles."
    ),

    // MORNING — YOUNG_CHILD
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Young children respond well to encouragement before daily tasks.",
        supportText = "A sentence like “I know you can do this” can support confidence and cooperation.",
        smallNote = "Encouragement can become emotional fuel."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Morning routines are easier when children know what comes next.",
        supportText = "Visual steps or repeated order can reduce stress and help them feel capable.",
        smallNote = "Predictability builds independence."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Children often need connection before focus.",
        supportText = "A short shared moment can make it easier for them to listen and transition.",
        smallNote = "A connected child is more ready to cooperate."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "A positive morning phrase can stay with a child all day.",
        supportText = "Simple words of belief can support emotional security and self-worth.",
        smallNote = "Your voice can become their inner voice."
    ),

    // MORNING — OLDER_CHILD
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children often respond better to respect than pressure in the morning.",
        supportText = "Inviting them into the plan can reduce conflict and support responsibility.",
        smallNote = "Respect often opens the door to cooperation."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children may need space before conversation early in the day.",
        supportText = "A gentle check-in can feel better than too many questions at once.",
        smallNote = "Presence can be powerful even without many words."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Confidence grows when older children feel trusted.",
        supportText = "Giving responsibility with warmth helps them feel capable instead of controlled.",
        smallNote = "Trust can build motivation from the inside."
    ),
    ParentingInsightText(
        moment = InsightMoment.MORNING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "A calm morning boundary can be more effective than repeated reminders.",
        supportText = "Clear expectations delivered respectfully can reduce arguments.",
        smallNote = "Firm can still be kind."
    ),

    // AFTERNOON — ANY
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Afternoons can bring emotional tiredness after many small demands.",
        supportText = "A quiet pause, snack, or playful moment can help your child reset.",
        smallNote = "Regulation often starts with slowing down."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Children often need decompression before they can talk about their day.",
        supportText = "Give them a little space first, then invite connection gently.",
        smallNote = "Not every child opens up immediately."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Play can help children process feelings they cannot fully explain.",
        supportText = "Creative activities can become a safe way to release stress.",
        smallNote = "Play is often emotional language."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "A short emotional check-in can prevent a bigger meltdown later.",
        supportText = "Ask one simple question and listen without rushing to fix.",
        smallNote = "Listening is already support."
    ),

    // AFTERNOON — TODDLER
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers may become overwhelmed faster in the afternoon.",
        supportText = "Hunger, tiredness, and too much stimulation can all look like difficult behavior.",
        smallNote = "The need behind the behavior matters."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers often calm through movement and sensory play.",
        supportText = "A simple activity like stacking, drawing, or gentle dancing can help reset emotions.",
        smallNote = "Little bodies often regulate by moving."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "A toddler’s “no” can sometimes mean “this feels hard”.",
        supportText = "Offering help without taking over can lower frustration.",
        smallNote = "Support can sound like: “I’m here with you.”"
    ),

    // AFTERNOON — YOUNG_CHILD
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Young children often reconnect through shared activity.",
        supportText = "Ten minutes of drawing, building, or reading together can refill their emotional cup.",
        smallNote = "Small shared moments build big security."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "After a busy day, children may need fewer instructions and more warmth.",
        supportText = "A gentle transition can help them move from stimulation to calm.",
        smallNote = "Warmth can make limits easier to accept."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Creativity can help children organize emotions.",
        supportText = "Drawing or storytelling can reveal feelings that are hard to say directly.",
        smallNote = "Art can speak before words are ready."
    ),

    // AFTERNOON — OLDER_CHILD
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children may share more when the conversation feels casual.",
        supportText = "Try talking during a walk, snack, or activity instead of face-to-face questioning.",
        smallNote = "Side-by-side talks can feel safer."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children often need help naming stress before solving it.",
        supportText = "Reflecting what you notice can help them feel understood.",
        smallNote = "Understanding comes before advice."
    ),
    ParentingInsightText(
        moment = InsightMoment.AFTERNOON,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Autonomy matters more as children grow.",
        supportText = "Offering choices within limits can reduce conflict and build responsibility.",
        smallNote = "Choice can turn control into cooperation."
    ),

    // EVENING — ANY
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Evening routines help children feel emotionally secure.",
        supportText = "Predictable rhythms can make the end of the day feel safe and calm.",
        smallNote = "A peaceful evening starts with small repeated moments."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Children often open up when the day becomes quieter.",
        supportText = "Gentle listening in the evening can strengthen trust and connection.",
        smallNote = "The quiet moments often matter most."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Connection before bedtime can help children release the day.",
        supportText = "A short story, a hug, or a calm conversation can support emotional comfort.",
        smallNote = "End the day with safety, not perfection."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Evenings are a good time to repair difficult moments.",
        supportText = "A simple “That was hard, and I love you” can rebuild closeness.",
        smallNote = "Repair is part of secure connection."
    ),

    // EVENING — TODDLER
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers feel safer when evening steps happen in the same order.",
        supportText = "Bath, pajamas, story, and cuddles can become emotional signals of safety.",
        smallNote = "Routines help little minds relax."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddler bedtime resistance often comes from needing connection.",
        supportText = "A few focused minutes can reduce repeated calls and frustration.",
        smallNote = "Sometimes the request is really: “Stay close.”"
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Soft voices help toddlers transition into rest.",
        supportText = "Lowering your pace and tone can help their nervous system slow down too.",
        smallNote = "Calm is contagious."
    ),

    // EVENING — YOUNG_CHILD
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Young children often process the day through stories.",
        supportText = "Reading together can help them understand feelings and feel close to you.",
        smallNote = "Stories can become emotional bridges."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Bedtime questions can reveal what a child carried all day.",
        supportText = "A gentle question like “What was hard today?” can invite emotional honesty.",
        smallNote = "Quiet questions often open big feelings."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Children sleep more peacefully when they feel emotionally understood.",
        supportText = "Validating feelings before sleep can reduce worry and resistance.",
        smallNote = "Feeling heard helps the body rest."
    ),

    // EVENING — OLDER_CHILD
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children may open up more when the home feels calm.",
        supportText = "Even a short evening conversation can build trust without pressure.",
        smallNote = "Trust grows in repeated safe moments."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children often need emotional privacy and steady availability.",
        supportText = "Let them know you are there without forcing them to talk immediately.",
        smallNote = "Availability can feel like love."
    ),
    ParentingInsightText(
        moment = InsightMoment.EVENING,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Reflection helps older children build emotional awareness.",
        supportText = "Asking what helped today can guide them toward self-understanding.",
        smallNote = "Reflection builds resilience."
    ),

    // BEDTIME — ANY
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Children often need reassurance before sleep.",
        supportText = "A calm voice and predictable goodbye can make bedtime feel emotionally safe.",
        smallNote = "Gentle endings help children settle."
    ),
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Bedtime is a powerful moment for emotional connection.",
        supportText = "A few warm words before sleep can stay with your child longer than you think.",
        smallNote = "End the day with connection."
    ),
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.ANY,
        mainText = "Small bedtime rituals can reduce uncertainty.",
        supportText = "Repeating the same calming steps helps children feel secure and ready to rest.",
        smallNote = "Rituals make rest feel predictable."
    ),

    // BEDTIME — TODDLER
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers may need help separating from the day.",
        supportText = "A short cuddle, simple story, or repeated phrase can make bedtime smoother.",
        smallNote = "Familiar words can become comfort."
    ),
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.TODDLER,
        mainText = "Toddlers often test bedtime limits when they need reassurance.",
        supportText = "Kind firmness helps them feel both loved and safe.",
        smallNote = "Boundaries can feel protective."
    ),

    // BEDTIME — YOUNG_CHILD
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Young children may share worries when the room gets quiet.",
        supportText = "Listening calmly before offering solutions can help worries feel smaller.",
        smallNote = "A heard worry is often a lighter worry."
    ),
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.YOUNG_CHILD,
        mainText = "Bedtime stories can help children organize emotions.",
        supportText = "Stories give feelings shape, language, and a safe ending.",
        smallNote = "Stories can help the heart settle."
    ),

    // BEDTIME — OLDER_CHILD
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Older children may not ask for comfort directly, but they still need it.",
        supportText = "A calm goodnight and a simple check-in can offer security without pressure.",
        smallNote = "Comfort can be quiet and still powerful."
    ),
    ParentingInsightText(
        moment = InsightMoment.BEDTIME,
        ageGroup = ChildAgeGroup.OLDER_CHILD,
        mainText = "Sleep comes easier when children feel emotionally safe.",
        supportText = "Respectful listening before bedtime can reduce tension and support rest.",
        smallNote = "Peaceful endings support better mornings."
    )
)