package com.suyash.planner2027.data

// Preloaded content — taken directly from the user's 2027 plan, nothing invented.

val SEED_HABITS: List<Habit> = listOf(
    Habit(title = "Drink 4L of water", weekly = false, sortOrder = 0),
    Habit(title = "Study 2–3 hours", weekly = false, sortOrder = 1),
    Habit(title = "Gym", weekly = true, weeklyTarget = 4, sortOrder = 2),
    Habit(title = "Technical learning (45–60 min)", weekly = true, weeklyTarget = 5, sortOrder = 3),
    Habit(title = "Call parents & brother", weekly = true, weeklyTarget = 4, sortOrder = 4),
    Habit(title = "Sleep 7–9 hours", weekly = false, sortOrder = 5),
    Habit(title = "Balanced, protein-rich diet", weekly = false, sortOrder = 6),
    Habit(title = "Read 15–20 minutes", weekly = false, sortOrder = 7),
    Habit(title = "Limit unnecessary screen time", weekly = false, sortOrder = 8)
)

// Category order drives grouping on the Goals screen.
val GOAL_CATEGORIES = listOf(
    "Fitness", "Academics", "Technical Skills",
    "Personal Development", "Financial", "Relationships & Experiences"
)

val SEED_GOALS: List<Goal> = listOf(
    Goal(category = "Fitness", text = "Build a fit, muscular and athletic physique", sortOrder = 0),
    Goal(category = "Fitness", text = "Improve strength and stamina", sortOrder = 1),
    Goal(category = "Academics", text = "At least an A grade in every subject (Sem 2 & 3)", sortOrder = 2),
    Goal(category = "Academics", text = "Maintain good attendance", sortOrder = 3),
    Goal(category = "Technical Skills", text = "Become proficient in C++", sortOrder = 4),
    Goal(category = "Technical Skills", text = "Advance Python and Java", sortOrder = 5),
    Goal(category = "Technical Skills", text = "Learn electronics and embedded systems", sortOrder = 6),
    Goal(category = "Technical Skills", text = "Complete 2–3 meaningful projects", sortOrder = 7),
    Goal(category = "Technical Skills", text = "Build a strong GitHub portfolio", sortOrder = 8),
    Goal(category = "Personal Development", text = "Become disciplined and confident", sortOrder = 9),
    Goal(category = "Personal Development", text = "Improve communication", sortOrder = 10),
    Goal(category = "Personal Development", text = "Read at least 6 books", sortOrder = 11),
    Goal(category = "Financial", text = "Save consistently", sortOrder = 12),
    Goal(category = "Financial", text = "Improve financial literacy", sortOrder = 13),
    Goal(category = "Financial", text = "Track expenses", sortOrder = 14),
    Goal(category = "Relationships & Experiences", text = "Maintain strong family relationships", sortOrder = 15),
    Goal(category = "Relationships & Experiences", text = "Build meaningful friendships", sortOrder = 16),
    Goal(category = "Relationships & Experiences", text = "Travel and explore", sortOrder = 17)
)

val SEED_SKILLS: List<Skill> = listOf(
    Skill(name = "C++"),
    Skill(name = "Python"),
    Skill(name = "Java"),
    Skill(name = "Electronics"),
    Skill(name = "Embedded Systems")
)

val QUOTES = listOf(
    "Consistency over motivation.",
    "Never miss twice.",
    "Discipline is choosing what you want most over what you want now.",
    "Small steps, every day.",
    "You don't have to be extreme, just consistent.",
    "Show up, especially when you don't feel like it.",
    "The work you do today decides tomorrow.",
    "Progress, not perfection.",
    "Done is better than perfect.",
    "Your future is built in the boring hours.",
    "Focus on the rep in front of you.",
    "Win the morning, win the day.",
    "Be stronger than your excuses.",
    "Hard now, easy later.",
    "Finish what you start.",
    "One more page. One more set. One more line of code.",
    "Direction beats speed.",
    "The habit is the goal.",
    "Quiet work, loud results.",
    "Earn it."
)
