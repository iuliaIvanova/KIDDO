package com.example.parentingsupport.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import com.example.parentingsupport.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.parentingsupport.data.ai.StoryRequest
import com.example.parentingsupport.data.ai.StoryRetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.rememberCoroutineScope
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val ScreenBg = Color(0xFFF6F1E8)
private val CardWhite = Color(0xFFFFFCF8)
private val PurpleText = Color(0xFF4C3F73)
private val PurpleSub = Color(0xFF8B7FA9)
private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFEFE8FB)
private val StoryLilac = Color(0xFFF1ECFF)
private val StoryMint = Color(0xFFE5F6EA)
private val StoryBlue = Color(0xFFE9EEFF)
private val StoryPink = Color(0xFFF8EDFF)
private val StoryPeach = Color(0xFFFFF2E8)
private val StoryYellow = Color(0xFFFFF4CC)
private val ErrorSoft = Color(0xFFFFEBEB)

data class StoryItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val tags: List<String>,
    val ageTag: String,
    val bgColor: Color,
    val imageRes: Int, // <--- Aceasta este linia nouă pentru poze
    val defaultPrompt: String,
    val storyText: String,
    val lesson: String
)

@Composable
fun StoriesScreen(navController: NavController) {
    val context = LocalContext.current

    var prompt by rememberSaveable { mutableStateOf("") }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var generatedStory by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var generatedTitle by rememberSaveable { mutableStateOf("Your Magical Story ✨") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedStory = remember { mutableStateOf<StoryItem?>(null) }
    val favorites = remember { mutableStateListOf<String>() }


    val tts = remember {
        TextToSpeech(context) { }
    }

    DisposableEffect(Unit) {
        tts.language = Locale.US
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val stories = remember {
        listOf(
            StoryItem(
                id = "pirate",
                title = "Pirate Adventure",
                subtitle = "Brave seas & hidden treasure",
                emoji = "🏴‍☠️",
                tags = listOf("Adventure", "Courage"),
                ageTag = "Age 2-4",
                bgColor = StoryLilac,
                imageRes = R.drawable.pirat,
                defaultPrompt = "My child wants a story about a brave little pirate searching for a magical treasure island.",
                storyText = """
The Little Pirate and the Golden Shell 🏴‍☠️🐚

Leo was a little pirate with a happy parrot named Coco 🦜

One sunny day, Leo sailed on the shiny blue sea 🌊

Suddenly, he heard a tiny sound.

“Help!” said a little turtle 🐢

The turtle could not reach the water.

Leo jumped down from his boat.
He gently picked up the turtle.
He carried it to the sea.

The turtle smiled.
“Thank you, Pirate Leo!”

Coco flapped his wings happily.

Leo found a shiny golden shell in the sand ✨

But the best treasure was not the shell.

The best treasure was helping a friend.

And Leo smiled all the way home.
        """.trimIndent(),
                lesson = "🌟 True courage means helping others."
            ),

            StoryItem(
                id = "dinosaur",
                title = "Dinosaur Discovery",
                subtitle = "A jungle full of wonder",
                emoji = "🦖",
                tags = listOf("Friendship", "Nature"),
                ageTag = "Age 3-5",
                bgColor = StoryMint,
                imageRes = R.drawable.dino1,
                defaultPrompt = "My child wants a story about a friendly dinosaur and a magical jungle adventure.",
                storyText = """
The Friendly Dinosaur 🦖🌿

In a bright green jungle full of giant trees and fluttering butterflies 🦋 lived a curious little explorer named Emma.

Emma loved adventures. She loved listening to the wind in the trees and imagining that every leaf was whispering a secret.

One day, while following a trail of golden flowers, she heard a tiny sound behind a bush.

“Rooo?” came a soft little voice.

Emma carefully moved the leaves aside and found a baby dinosaur with shiny green skin and kind round eyes.

“I’m Zibo,” said the dinosaur.
“I got lost... and I’m scared.”

Emma smiled gently.
“That’s okay,” she said. “Sometimes I feel scared too.”

So the two new friends began walking together through the jungle 🌴
They crossed a sparkling stream 🌊
They climbed soft mossy rocks 🪨
They watched colorful birds flying overhead 🐦

As the sun began to set, the shadows grew longer.

Zibo trembled.
“I don’t like the dark,” he whispered.

Emma took his tiny dinosaur hand.
“You’re not alone,” she said.

They sat together under a glowing tree while fireflies danced around them like floating stars ✨ Soon, the jungle no longer felt scary at all.

Then, in the distance, they heard a happy dinosaur call.
Zibo’s family had been searching for him!

Before leaving, Zibo hugged Emma tightly.

“You helped me feel brave,” he said.

Emma smiled.
“And you helped me discover a wonderful friend.”

From that day on, Emma always believed that the best adventures are the ones you share with a friend. 💚
        """.trimIndent(),
                lesson = "🌟 Friends make fears feel smaller."
            ),

            StoryItem(
                id = "space",
                title = "Space Journey",
                subtitle = "Rocket dreams among the stars",
                emoji = "🚀",
                tags = listOf("Imagination", "Science"),
                ageTag = "Age 6-8",
                bgColor = StoryBlue,
                imageRes = R.drawable.cosmonaut,
                defaultPrompt = "My child wants a story about a magical rocket and a journey through space.",
                storyText = """
The Rocket to the Laughing Planet 🚀⭐

Tom loved looking at the stars every night. He wondered if planets had songs, if moons could glow brighter when children smiled, and if rockets ever got lonely.

One evening, as Tom tucked his favorite toy rocket under his arm, it suddenly blinked with silver light.

“Ready for launch?” it asked.

Tom gasped.
“Yes!”

WHOOSH! 🚀

The rocket zoomed past stars, past moons, past colorful planets and glittering comets ☄️ until it landed on a soft, bouncy planet where everyone laughed like music.

Tiny aliens bounced happily all around him.

“Why is everyone so cheerful here?” Tom asked.

A little alien smiled.
“Because on this planet, we always help one another.”

Just then, Tom noticed a small robot sitting sadly beside a rock 🤖
Its wheel had fallen off.

Tom knelt beside it and carefully fixed the wheel back in place.

The robot beeped with joy.
The aliens clapped.
The whole planet sparkled brighter ✨

The alien king smiled at Tom.
“You brought kindness with you. That is the strongest fuel in the universe.”

When Tom returned home, the stars outside his window looked even more magical than before.

And every time he looked up at the sky, he remembered:
the most beautiful worlds are the ones filled with kindness. 🌌
        """.trimIndent(),
                lesson = "🌟 Kindness can brighten every world."
            ),

            StoryItem(
                id = "fairy",
                title = "Fairy Tale Magic",
                subtitle = "A glowing valley of wonder",
                emoji = "🧚",
                tags = listOf("Magic", "Kindness"),
                ageTag = "Age 5-7",
                bgColor = StoryPink,
                imageRes = R.drawable.fairy,
                defaultPrompt = "My child wants a fairy tale about a magical flower, a fairy, and a valley full of light.",
                storyText = """
The Magic Flower 🧚🌸

In a glowing valley where soft pink clouds floated low above the hills, there lived a kind little girl named Lily.

One evening, as the moon rose quietly into the sky, Lily noticed a tiny flower shining in the grass. It sparkled like a star fallen from the heavens ✨

As she bent down to look closer, a tiny fairy appeared in a swirl of golden dust.

“This is no ordinary flower,” said the fairy.
“It grows brighter whenever someone chooses kindness.”

Lily’s eyes filled with wonder.

The next morning, she helped a tired little bird find water 🐦
The flower glowed brighter.

Then she picked up apples for an old gardener and gave him a cheerful smile 🍎
The flower shone even more.

Later, she comforted a lost child who was afraid of the forest path.
The flower glimmered so brightly it lit up the whole valley.

The fairy returned and smiled.
“You have discovered the secret,” she said.
“Real magic grows in a kind heart.”

Lily held the glowing flower close and looked at the peaceful valley around her.

From then on, she knew that every small kind act could bring a little more light into the world. 💖
        """.trimIndent(),
                lesson = "🌟 Kindness makes the world more magical."
            ),

            StoryItem(
                id = "animal",
                title = "Animal Friends",
                subtitle = "A warm forest friendship",
                emoji = "🐶",
                tags = listOf("Animals", "Care"),
                ageTag = "Age 2-4",
                bgColor = StoryMint,
                imageRes = R.drawable.petfriendly,
                defaultPrompt = "My child wants a story about a little explorer making friends with animals in the forest.",
                storyText = """
Animal Friends 🐶🐱🐰

In a peaceful forest where the leaves danced in the sunshine, there lived a gentle child named Mia.

Mia loved animals more than anything. She always listened for birdsong, watched squirrels hop through branches, and smiled at every tiny creature she met.

One morning, while walking along a flower path, she found a lost puppy 🐶, a sleepy kitten 🐱, and a shy little bunny 🐰 sitting under a tree.

They looked worried.

“Don’t worry,” Mia said softly. “I’ll help you.”

She made them a cozy little resting place from leaves and wildflowers 🍃🌼
She shared berries.
She brought water.
She told them funny stories until they felt safe again.

Soon, the puppy wagged its tail.
The kitten purred.
The bunny did a tiny happy hop.

Then, far away, Mia heard familiar animal calls.
Their families were looking for them!

One by one, the animals ran home—but before they left, they each gave Mia a loving goodbye.

The puppy licked her hand.
The kitten rubbed against her shoe.
The bunny nuzzled her gently.

Mia smiled with a warm heart.
She had not only helped them—she had made new friends.

And the forest seemed to whisper all around her:
kindness is the language every creature understands. 🌳💛
        """.trimIndent(),
                lesson = "🌟 Caring creates beautiful friendships."
            ),

            StoryItem(
                id = "superhero",
                title = "Superhero Mission",
                subtitle = "The power of a kind heart",
                emoji = "🦸",
                tags = listOf("Hero", "Kindness"),
                ageTag = "Age 6-8",
                bgColor = StoryBlue,
                imageRes = R.drawable.superhero,
                defaultPrompt = "My child wants a superhero story about kindness being the greatest power.",
                storyText = """
The Small Hero 🦸✨

Max dreamed of becoming a superhero.

He imagined flying over cities, wearing a bright cape, and saving the day with incredible powers.

But one morning, something surprising happened.

At school, a child dropped a huge pile of books 📚
Max hurried over and helped pick them up.

Later, another child sat alone and looked sad 😢
Max sat beside them and listened kindly.

Then on the playground, a younger child felt too nervous to join a game.
Max smiled and said,
“Come play with us. I’ll stay with you.”

That night, as Max looked at his superhero poster, the room filled with a warm golden glow.

His toy hero figure shimmered and said,
“You used your greatest power today.”

“My power?” Max asked.

“Yes,” said the toy hero.
“Kindness.”

Max looked down at his own hands and smiled.

He had not flown through the sky.
He had not lifted cars.
He had not shot lasers.

But he had made people feel safe, seen, and happy.

And in that moment, Max understood:
being a real hero means making the world better, one kind action at a time. 🌟
        """.trimIndent(),
                lesson = "🌟 Kindness is the greatest superpower of all."
            ),

            StoryItem(
                id = "ocean",
                title = "Ocean Adventure",
                subtitle = "Secrets under the waves",
                emoji = "🌊",
                tags = listOf("Ocean", "Friendship"),
                ageTag = "Age 3-6",
                bgColor = StoryBlue,
                imageRes = R.drawable.ocean,
                defaultPrompt = "My child wants a story about a magical ocean, a dolphin, and a friendly sea turtle.",
                storyText = """
The Secret of the Ocean Kingdom 🌊🐬

One bright morning, a cheerful little explorer named Mia put on her golden diving suit and jumped into the sparkling sea. Bloop! 💦

Under the water, everything shimmered blue and silver. Little fish swam past her nose 🐠, sea plants danced softly, and sunbeams twinkled through the waves.

Soon, Mia met a smiling dolphin 🐬 and a kind sea turtle 🐢

“Welcome!” said the dolphin.
“We need your help.”

The turtle pointed with his flipper toward a beautiful underwater path.
“At the end of the coral road is the Ocean Kingdom,” he said, “but the magic pearl that lights the palace has gone missing.”

Mia looked around in surprise.

So the three friends swam together past pink coral, golden shells, and tiny seahorses. They searched beside rocks, behind seaweed, and near a sleepy starfish ⭐

Then Mia noticed something glowing inside a giant shell.

“The pearl!” she said.

She gently lifted it and carried it back to the ocean palace, where the pearl began to shine brighter than ever ✨

The whole kingdom lit up with blue light.
The fish danced.
The dolphin leaped happily.
The turtle smiled warmly.

“Thank you, Mia,” said the turtle.
“You brought the light back.”

Mia laughed and looked around at the glowing sea.
It felt like a dream.

And as she waved goodbye, she knew she would always remember the day she discovered the secret of the Ocean Kingdom. 💙
        """.trimIndent(),
                lesson = "🌟 Helping others brings light to the world."
            ),

            StoryItem(
                id = "knight",
                title = "Little Knight",
                subtitle = "A castle, a dragon, and a brave heart",
                emoji = "🏰",
                tags = listOf("Courage", "Friendship"),
                ageTag = "Age 5-7",
                bgColor = StoryLilac,
                imageRes = R.drawable.medieval,
                defaultPrompt = "My child wants a story about a little knight and a friendly golden dragon in a magical castle.",
                storyText = """
The Little Knight and the Golden Dragon 🏰🐉

Far beyond the hills, where castle towers touched the clouds, lived a cheerful little knight named Leo.

Leo wore shining armor, a red cape, and carried a small silver sword. But even more than adventures, Leo loved helping others.

One day, while exploring the grand castle gate, he heard a tiny sniffle.

There, sitting on top of a treasure chest, was a little golden dragon with bright blue eyes.

“Why are you sad?” Leo asked gently.

The dragon sighed.
“I lost my lucky crystal, and now I’m afraid to fly.”

Leo smiled.
“Then I’ll help you find it.”

Together they searched the castle courtyard, the old stone bridge, and the garden full of roses 🌹
They looked beside the fountain.
They searched under the flags.
They even peeked near the knight helmets in the great hall.

At last, Leo spotted something sparkling between two golden coins.

“Here it is!” he cried.

The dragon’s eyes lit up with joy.
“My crystal!”

He held it close, flapped his tiny wings, and rose into the air with a happy laugh.

“You are a true knight,” the dragon said.

Leo smiled.
“A true knight helps friends feel brave.”

From that day on, Leo and the golden dragon explored the castle together, sharing courage, laughter, and magical adventures. ✨
        """.trimIndent(),
                lesson = "🌟 Real bravery means helping someone feel safe."
            ),

            StoryItem(
                id = "train",
                title = "Magic Train",
                subtitle = "A journey through clouds and stars",
                emoji = "🚂",
                tags = listOf("Adventure", "Imagination"),
                ageTag = "Age 2-5",
                bgColor = StoryMint,
                imageRes = R.drawable.train,
                defaultPrompt = "My child wants a story about a magical train traveling through clouds, stars, and castles.",
                storyText = """
The Magic Train Journey 🚂⭐

Noah loved trains more than anything.

Every day he played with his toy train and imagined wonderful places far away.

One evening, just as the sky turned pink and purple, his little train began to glow.

“Climb aboard!” said the train with a happy whistle.

Noah blinked.
“A real magic train?”

“Yes!” said the train.
“Today we travel through the clouds!”

Choo-choo! 🚂

The train puffed shiny golden steam and rolled high into the sky. It passed soft white clouds ☁️, tall mountains ⛰️, bright stars ⭐, and even a glowing castle far away.

Noah laughed with delight.

But soon they saw a tiny robot sitting sadly beside the tracks.

“My lantern went out,” said the robot.
“Now I can’t see the stars.”

Noah reached into the train and found a little golden lamp.
“Here,” he said kindly.

The robot smiled as the lantern lit up with warm light ✨

“Thank you,” he said.

The magic train whistled happily and rolled on through the sparkling sky.

When Noah returned home, he snuggled into bed with a smile.

He had learned that the best journeys are even more magical when you help someone along the way. 💛
        """.trimIndent(),
                lesson = "🌟 Kindness makes every journey brighter."
            ),

            StoryItem(
                id = "wizard",
                title = "Little Wizard",
                subtitle = "Magic school full of wonder",
                emoji = "🧙",
                tags = listOf("Magic", "Learning"),
                ageTag = "Age 5-8",
                bgColor = StoryPink,
                imageRes = R.drawable.vrajitoare,
                defaultPrompt = "My child wants a story about a little wizard girl learning magic at a magical school.",
                storyText = """
The Little Wizard Academy 🧙✨

In a tall magical school with glowing windows and floating lights, there studied a bright little wizard girl named Sofia.

Sofia wore a purple hat with golden stars and carried a wand that sparkled every time she smiled.

She loved magic class, especially when books fluttered open by themselves and tiny lights danced in the air.

One day, her teacher announced:
“Today we learn the most powerful spell of all.”

Sofia stood tall, ready to try.

But just then, she noticed her friend Ava sitting quietly beside a bubbling potion pot.
Ava looked worried.

“My spell won’t work,” Ava whispered.
“I think I’m not good enough.”

Sofia walked over and sat beside her.
“That’s okay,” she said kindly. “We can try together.”

They opened the spellbook 📖
They stirred the potion.
They whispered the magic words slowly.

Sofia lifted her wand and said,
“Let kindness lead the light.” ✨

Suddenly, golden sparkles twirled around the room. Ava’s potion glowed. The candles shimmered. Even the little owl by the window flapped its wings proudly 🦉

The teacher smiled.
“Well done, Sofia. You remembered the secret.”

“The secret?” Sofia asked.

The teacher nodded.
“The strongest magic grows when we help others believe in themselves.”

Sofia smiled warmly at Ava.

And from that day on, Sofia knew that real magic was not only in wands and potions—
it was also in kindness, patience, and helping a friend shine. 💜
        """.trimIndent(),
                lesson = "🌟 The strongest magic is helping others shine."
            )
        )
    }
    val favoriteStories = stories.filter { favorites.contains(it.id) }
    val regularStories = stories.filterNot { favorites.contains(it.id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 90.dp)
    ){
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = PurpleText,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        item {
            StoriesTopSection(
                prompt = prompt,
                onPromptChange = { prompt = it },
                isLoading = isLoading,
                onGenerateClick = {

                    errorMessage = null

                    if (prompt.isBlank()) {
                        errorMessage = "Please write a short idea for the story ✍️"
                    } else {

                        isLoading = true

                        coroutineScope.launch {
                            try {
                                val request = StoryRequest(
                                    prompt = prompt.trim()
                                )

                                val response = withContext(Dispatchers.IO) {
                                    StoryRetrofitInstance.api.generateStory(request)
                                }

                                generatedStory = response.story
                                errorMessage = null

                            } catch (e: Exception) {
                                errorMessage = "Network error: ${e.localizedMessage}"
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                }
            )
        }

        item {
            if (!errorMessage.isNullOrBlank()) {
                ErrorCard(errorMessage!!)
            }
        }
        item {
            if (!generatedStory.isNullOrBlank()) {
                GeneratedStoryPreview(
                    title = generatedTitle,
                    story = generatedStory!!,
                    onRead = {
                        tts.speak(generatedStory, TextToSpeech.QUEUE_FLUSH, null, "generated_story")
                    },
                    onClose = {
                        generatedStory = null
                    }
                )
            }
        }

        if (favoriteStories.isNotEmpty()) {
            item {
                Text(
                    text = "Favorite Stories ❤️",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }

            items(favoriteStories.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    pair.forEach { story ->
                        StoryCard(
                            modifier = Modifier.weight(1f),
                            story = story,
                            isFavorite = favorites.contains(story.id),
                            onToggleFavorite = {
                                if (favorites.contains(story.id)) {
                                    favorites.remove(story.id)
                                } else {
                                    favorites.add(story.id)
                                }
                            },
                            onClick = {
                                selectedStory.value = story
                            }
                        )
                    }

                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Text(
                text = if (favoriteStories.isNotEmpty()) "More Stories ✨" else "Popular Stories",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleText,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
            )
        }

        items(regularStories.chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                pair.forEach { story ->
                    StoryCard(
                        modifier = Modifier.weight(1f),
                        story = story,
                        isFavorite = favorites.contains(story.id),
                        onToggleFavorite = {
                            if (favorites.contains(story.id)) {
                                favorites.remove(story.id)
                            } else {
                                favorites.add(story.id)
                            }
                        },
                        onClick = {
                            selectedStory.value = story
                        }
                    )
                }

                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
    selectedStory.value?.let { story ->
        StoryDialog(
            story = story,
            isFavorite = favorites.contains(story.id),
            onDismiss = { selectedStory.value = null },
            onToggleFavorite = {
                if (favorites.contains(story.id)) {
                    favorites.remove(story.id)
                } else {
                    favorites.add(story.id)
                }
            }
        )
    }
}

private val titleFromPrompt: String
    get() = ""

@Composable
private fun StoriesTopSection(
    prompt: String,
    onPromptChange: (String) -> Unit,
    isLoading: Boolean,
    onGenerateClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 18.dp),
        shape = RoundedCornerShape(34.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleVeryLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Let’s create a story\nfor your child ✨",
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurpleText
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Tell me what your child is interested in today!",
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = PurpleSub
                    )
                }

                Surface(
                    modifier = Modifier.size(62.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.55f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = "AI",
                            tint = PurpleSoft,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            PromptInputCard(
                prompt = prompt,
                onPromptChange = onPromptChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onGenerateClick,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(PurpleLight, PurpleSoft)
                            ),
                            shape = RoundedCornerShape(30.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Creating magical story...",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "Generate Story",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PromptInputCard(
    prompt: String,
    onPromptChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                shape = CircleShape,
                color = PurpleVeryLight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "👧",
                        fontSize = 26.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "My child wants a story about...",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText
                )

                Spacer(modifier = Modifier.height(8.dp))

                BasicTextField(
                    value = prompt,
                    onValueChange = onPromptChange,
                    textStyle = TextStyle(
                        color = PurpleText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (prompt.isBlank()) {
                            Text(
                                text = "Enter your child’s interests here...",
                                fontSize = 15.sp,
                                color = PurpleSub
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }
    }
}

@Composable
private fun StoryLoadingCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = PurpleSoft
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = ErrorSoft),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Error",
                color = Color(0xFFB3261E),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = Color(0xFFB3261E),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun GeneratedStoryPreview(
    title: String,
    story: String,
    onRead: () -> Unit,
    onClose: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = PurpleSub)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = PurpleVeryLight),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = story,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PurpleText,
                    lineHeight = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

            }
        }
    }
}
@Composable
private fun StoryCard(
    modifier: Modifier = Modifier,
    story: StoryItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (pressed) 0.97f else 1f, label = "storyScale")

    Card(
        modifier = modifier
            .height(260.dp) // <--- AM ADĂUGAT ÎNĂLȚIME FIXĂ (Cardurile vor fi mereu egale)
            .scale(scale)
            .clickable {
                pressed = true
                onClick()
                pressed = false
            },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = story.bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp) // Redus puțin pentru aspect mai "flat"
    ) {
        Column(
            modifier = Modifier.padding(12.dp) // Redus de la 14 la 12 pentru compactare
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp) // <--- LIMITĂ FIXĂ PENTRU IMAGINE
            ) {
                StoryImage(story = story)

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .size(32.dp) // Micșorat puțin butonul
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color(0xFFE55A84) else PurpleText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StoryChip(text = story.ageTag)
                if (story.tags.isNotEmpty()) {
                    StoryChip(text = story.tags.first())
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = story.title,
                fontSize = 16.sp, // Folosim mărime fixă în loc de headlineMedium pentru control mai bun
                fontWeight = FontWeight.Bold,
                color = PurpleText,
                maxLines = 1, // <--- IMPORTANT: Nu lasă titlul să împingă restul textului jos
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = story.subtitle,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = PurpleSub,
                maxLines = 2, // Limitează subtitlul la maxim 2 rânduri
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f)) // Împinge textul de "Tap to read" jos de tot, la același nivel pe toate cardurile

            Text(
                text = "📖 Tap to read",
                fontSize = 11.sp,
                color = PurpleSoft,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StoryImage(story: StoryItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp) // Am pus 110.dp ca să fie compact și egal pe toate cardurile
            .clip(RoundedCornerShape(22.dp))
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        // Folosim Image pentru a încărca pozele tale (pirat.png, dinozaurii.png, etc.)
        Image(
            painter = painterResource(id = story.imageRes),
            contentDescription = story.title,
            modifier = Modifier.fillMaxSize(),
            // ContentScale.Crop asigură că poza umple tot spațiul fără să se deformeze
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter
        )
    }
}

@Composable
private fun StoryChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.75f))
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = PurpleText,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StoryDialog(
    story: StoryItem,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        containerColor = CardWhite,
        shape = RoundedCornerShape(30.dp),
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box {
                    StoryImage(story)

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFE55A84) else PurpleText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = story.title,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "⏱ 2 min read • ${story.ageTag}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PurpleSub
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = PurpleVeryLight),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = story.storyText,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = PurpleText
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))


                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurpleSoft,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Close",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}
@Composable
private fun SmallActionButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.wrapContentHeight(),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PurpleVeryLight,
            contentColor = PurpleText
        )
    ) {
        Icon(icon, contentDescription = text, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}





