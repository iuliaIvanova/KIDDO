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
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.Alignment
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.rememberCoroutineScope
import java.util.Locale
import androidx.compose.foundation.layout.offset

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
🏴‍☠️ Pirate Adventure

Leo was a tiny pirate with a big smile and a little parrot named Coco. 🦜🌊

Every morning, they sailed across the sparkling blue sea searching for treasure.

One sunny day, Leo found an old bottle floating in the water.

Inside was a treasure map. ✨

“Let’s go!” Leo laughed excitedly.

Soon, they sailed past singing whales and sleepy turtles. 🐋🐢

But suddenly—

CRASH! 💨

A small boat hit the rocks nearby.

Inside sat another little pirate who looked scared and sad.

Leo looked at the treasure map… then at the little pirate.

Without waiting, he jumped into action and helped repair the broken boat. 🛠️💛

“Thank you,” the little pirate smiled warmly.

As the sun began to set, something magical happened.

Under the boat, Leo discovered a tiny treasure chest filled with glowing seashells and golden stars. ✨🌟

Leo giggled happily.

“The best treasure,” he said softly,
“is helping others.”

That evening, Leo and Coco sailed into the golden sunset, sharing kindness wherever they went. 🌈🌊

🌟 Moral
Kindness is the greatest treasure of all. 💛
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
🦖 Dinosaur Discovery

Lily and Max loved exploring the jungle together. 🌿✨

One sunny morning, they followed a sparkling river deep into the forest.

Suddenly—

CRACK! 🌿

A bush began to shake.

Slowly, a tiny green dinosaur peeked out from behind the leaves. 🦖💚

He had shiny eyes, tiny feet, and the sweetest little smile.

“Hello,” he whispered shyly.
“My name is Dino.”

Lily and Max looked at each other in surprise.

“A real dinosaur?!” Max gasped.

Soon, the three new friends explored magical waterfalls, glowing caves, and giant colorful flowers together. 🌈✨

But as dark clouds filled the sky…

BOOM! ⛈️

Thunder rumbled loudly through the jungle.

Max became scared.

Dino gently smiled and placed his tiny paw on Max’s shoulder.

“It’s okay to feel afraid sometimes,” he said softly.
“Friends help each other feel brave.”

Together, they crossed a shaky wooden bridge above a rushing river. 🌉💛

Step by step…
Slowly and carefully…

They made it safely across.

And when they reached the other side, warm golden sunlight filled the jungle once again. ☀️✨

That evening, glowing fireflies danced around the trees like tiny stars.

Before saying goodbye, Dino gave Max a sparkling crystal.

“So you always remember,” Dino whispered,
“that brave hearts grow stronger with friends beside them.” 💚

Max smiled happily as the jungle glowed softly around them.

Because every adventure feels less scary with good friends nearby. 🌟

🌟 Moral
True friends help us feel brave, safe, and loved. 💛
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
🚀 Space Journey

Leo dreamed of visiting the stars every single night. 🌙✨

One evening, he climbed into his tiny rocket ship with his little robot friend, Beep. 🤖💙

“Ready for takeoff?” Beep beeped excitedly.

Leo smiled.

“Ready!”

3… 2… 1…

WHOOSH! 🚀✨

The rocket zoomed high above the clouds and into sparkling space.

Outside the window, colorful planets glowed like giant marbles. 🪐🌈

Leo and Beep floated happily past shooting stars and shiny moons.

Soon, they landed on a magical planet filled with glowing crystal trees and floating lights. ✨

Everything felt quiet and beautiful.

But suddenly, Beep’s lights began to flicker.

“Oh no…” Leo whispered.
“Your battery is running out.”

The little robot looked worried.

Leo took a deep breath and looked around carefully.

Then he spotted a glowing energy crystal hidden between the rocks. 💎🌟

“Maybe this will help!”

Carefully, Leo placed the crystal inside Beep’s tiny backpack.

BEEP! 💙

The robot lit up brightly again.

“You saved me!” Beep cheered happily.

Leo laughed and hugged his little robot friend tightly.

As they flew home through the glittering stars, Leo smiled softly.

Because the greatest adventures happen when we help our friends and never stop believing in ourselves. 🚀✨

🌟 Moral
Helping others and being brave can lead to amazing adventures. 💛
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
🧚‍♀️ Fairy Tale Magic

Luna was a little fairy with sparkling wings and a tiny silver wand. ✨🌸

Every morning, she flew through the magical forest spreading fairy dust over flowers and sleepy trees.

One sunny day, Luna noticed something strange.

The flowers looked sad. 🌺
The butterflies had stopped dancing. 🦋
And the magical forest no longer sparkled.

“Oh no…” Luna whispered softly.

Then she heard a tiny cry nearby.

Behind a tree sat a little bunny holding a broken lantern. 🐰💧

“My lantern stopped glowing,” the bunny sniffled sadly.

Luna smiled kindly.

“Don’t worry,” she said softly.
“We’ll fix it together.”

So the two friends traveled through the forest searching for the missing magic. 🌿✨

They crossed sparkling bridges, followed glowing fireflies, and helped every little animal they met along the way. 🌟

They helped a bird fix its nest. 🐦
They shared berries with hungry squirrels. 🍓
And they comforted a frightened fox hiding in the rain. 🦊💛

With every kind thing they did…

The bunny’s lantern glowed brighter.

Brighter…

And brighter. ✨

Suddenly—

WHOOSH! 🌟

Golden light filled the forest once again.

The flowers bloomed beautifully. 🌸
Butterflies danced through the air. 🦋
And the magical trees sparkled under the glowing sky.

“The magic came back!” the bunny cheered happily.

Luna smiled warmly.

Because she had discovered something very important:

The strongest magic of all is kindness. 💛✨

🌟 Moral
Kindness and helping others can bring light and magic everywhere. 🧚‍♀️💛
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
🐾 Animal Friends

Mia and Noah loved visiting the magical forest near their home. 🌿✨

Every morning, friendly little animals waited there to play with them. 🐰🐶🐱

The bunnies hopped through the grass.
The birds sang cheerful songs. 🐦
And the tiny puppies chased butterflies under the warm sunshine. 🦋☀️

But one day, Mia noticed a little hedgehog sitting all alone under a flower bush. 🦔💧

He looked sad and scared.

“What’s wrong?” Noah asked gently.

“I can’t find my family,” the tiny hedgehog whispered.

Mia knelt beside him with a warm smile.

“Don’t worry,” she said softly.
“We’ll help you.”

Soon, all the animal friends joined the search. 🌟

The bunny sniffed the path. 🐰
The puppy barked excitedly. 🐶
And the little bird flew high above the trees looking for clues. 🕊️✨

Together, they crossed tiny bridges, explored flower fields, and followed sparkling footprints through the forest. 🌸🌿

Then suddenly—

Rustle… rustle…

A family of hedgehogs appeared from behind the bushes.

“There you are!” Mama Hedgehog cried happily. 💛

The little hedgehog ran into her arms with a big smile.

“Thank you for helping me,” he whispered warmly.

As the sun began to set, the forest glowed with tiny dancing fireflies. 🌙✨

Mia and Noah smiled happily at their animal friends.

Because every adventure feels warmer when kindness leads the way. 🐾💛

🌟 Moral
Helping others and being kind makes everyone feel safe and loved. ✨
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
🦸‍♂️ Superhero Mission

“Mommy… do superheroes only live in movies?” little Ethan asked one night while holding his teddy bear tightly. 🌙✨

His mommy smiled softly.

“No, sweetheart,” she whispered.
“Some superheroes are real… and they don’t always wear capes.” 💛

Ethan’s eyes grew curious.

And that’s where tonight’s story begins… 🌟

In a bright busy city filled with tall buildings and shining lights, lived a little boy named Leo. 🏙️✨

Leo had a red cape, shiny boots, and a big dream:

He wanted to become a superhero.

Every morning, Leo practiced his “superhero skills.”

He jumped over puddles. 💦
He rescued toys from under the couch. 🧸
And he even helped carry groceries for his grandma. 🛍️

“Being a hero means helping others,” his mommy always said.

One sunny afternoon, Leo was playing in the park when he heard someone crying softly nearby.

Under a tree sat a little girl holding a broken toy bunny. 🐰💧

“It was my favorite toy…” she sniffled sadly.

Leo looked at the broken bunny.

Then he looked at the little girl’s tears.

His superhero heart knew exactly what to do. 💛

“Don’t worry,” Leo said kindly.
“Super Leo is here!”

The little girl giggled through her tears.

Leo carefully carried the toy bunny home and spent the afternoon fixing it with glue, tape, and lots of patience. ✨

But just as he finished—

BOOM! ⛈️

Dark clouds filled the sky.

Rain began pouring across the city.

People hurried everywhere trying to stay dry.

As Leo looked outside, he noticed something important:

An elderly man was struggling to carry his groceries through the rain. 🛍️☔

Without thinking twice, Leo grabbed his tiny umbrella and ran outside.

“I’ll help you!” he shouted bravely.

The rain splashed around his boots as he helped carry the heavy bags safely across the street.

“Thank you, little hero,” the man smiled warmly.

Leo’s heart felt warm and happy inside.

Later that evening, Leo returned to the park and gave the repaired bunny back to the little girl.

Her eyes sparkled with joy.

“You really ARE a superhero!” she cheered happily.

Leo looked down at his little red cape fluttering in the wind.

Maybe superheroes didn’t need to fly.

Maybe they didn’t need laser eyes or giant powers.

Maybe…

Being kind was the greatest superpower of all. 🌟💛

That night, as the stars twinkled above the city, Leo smiled sleepily in bed.

Because deep inside, he finally understood something magical:

Even the smallest hearts can make a very big difference. ✨🦸‍♂️

🌙 Moral
Real superheroes help others, show kindness, and make the world a happier place. 💛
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
🌊 Ocean Adventure

“Mommy… what lives deep under the ocean?” little Ava whispered one bedtime. 🌙✨

Her mommy smiled softly.

“Far beneath the sparkling waves,” she whispered,
“there’s a magical underwater world full of wonderful surprises…”

Ava’s eyes sparkled with excitement.

And that’s where tonight’s story begins… 🐬💙

One sunny morning, a little explorer named Finn climbed into his tiny yellow submarine. 🌊🚤

Beside him floated his best dolphin friend, Splash. 🐬✨

“Ready for an ocean adventure?” Splash clicked happily.

Finn grinned.

“Ready!”

Down they went…

Deeper and deeper beneath the waves.

Outside the submarine window, colorful fish swam past glowing coral reefs. 🐠🌈
Sea turtles drifted slowly through the water. 🐢
Tiny bubbles floated everywhere like underwater stars. ✨

Everything felt peaceful and magical.
Soon, Finn and Splash discovered a hidden underwater cave glowing with blue crystal lights. 💎🌊
“Wow…” Finn whispered softly.

But suddenly—

A tiny baby seahorse darted toward them crying. 🐴💧

“My family is lost!” he sniffled sadly.

Finn’s heart felt worried.

“Don’t worry,” he said gently.
“We’ll help you find them.”

So the friends searched all across the ocean.

They swam past dancing jellyfish. 🌟
They crossed giant coral tunnels. 🪸
And they followed sparkling shells along the sandy ocean floor.

Finally, near a glowing reef, they heard happy voices calling.

“There you are!” cried Mama Seahorse joyfully.
The baby seahorse smiled brightly and hugged his family tightly. 💛
“Thank you for helping me,” he whispered.

As Finn watched the happy family together, his heart felt warm inside.

Because the ocean’s greatest treasure wasn’t hidden gold…

It was kindness and friendship. 🌊✨

🌙 Moral
Helping others and being kind makes every adventure more beautiful. 💙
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
🏰 Little Knight

“Mommy… are knights always brave?” little Noah asked softly before bedtime. ⚔️✨

His mommy smiled warmly.

“Real bravery,” she whispered,
“means helping others even when you feel afraid.”

Noah thought quietly.

And that’s where tonight’s story begins… 🌙

Far away beside a shining castle, lived a little knight named Oliver. 🏰🛡️

Oliver wore silver armor, tiny brown boots, and carried a wooden sword made by his grandfather.

But even though he dreamed of becoming a great knight…
Sometimes Oliver still felt scared.
One morning, while exploring near the castle forest, Oliver heard a strange little cry.
“Help!”
Behind the bushes sat a tiny golden dragon tangled in vines. 🐉💛

The dragon looked frightened.

“Please don’t be scared of me,” he whispered sadly.

Oliver’s knees trembled a little.
He had never seen a dragon before.

But then he remembered what his mommy always said:
“Kind hearts are stronger than fear.” 💛
Slowly, Oliver stepped closer.

“It’s okay,” he said gently.
“I’ll help you.”

Carefully, Oliver untangled the vines while the little dragon watched nervously.

“You saved me!” the dragon cheered happily.

From that moment on, the two became best friends. ✨

Together they explored magical forests, crossed sparkling rivers, and watched sunsets beside the castle towers.

And little by little…
Oliver stopped feeling so afraid.
Because courage grows stronger when kindness leads the way. 🌟

🌙 Moral
Being brave means helping others, even when something feels scary. 💛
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
🚂 Magic Train

“Mommy… where do trains go at night?” little Mia whispered sleepily. 🌙✨

Her mommy smiled softly.

“Some trains,” she whispered,
“travel far beyond the clouds…”

Mia’s eyes grew wide.
And that’s where tonight’s story begins… ☁️🚂
One magical evening, a shiny golden train appeared outside Mia’s window.

CHOOO! 🚂✨

Its windows sparkled like stars, and soft clouds swirled around the wheels.
A smiling conductor tipped his hat.

“All aboard the Magic Train!”

Mia climbed aboard excitedly.
Inside, the train glowed with warm golden lights. 🌟
The seats felt soft like marshmallows. ☁️
And tiny stars twinkled across the ceiling.

Soon—

CHOOO!

The train lifted gently into the sky.

Up above the clouds they traveled, passing moonbeams, rainbow stars, and floating islands made of candy. 🌈🍭

Mia laughed happily as she watched magical birds soar beside the train.

But suddenly, the train slowed down.

“Oh dear,” said the conductor kindly.
“One of the little star lanterns has gone dark.”

Without the glowing lantern, the sky path ahead became difficult to see.
Mia looked around carefully.
Then she noticed a tiny fallen star hidden near the train tracks. ⭐✨
“Maybe this can help!” she said excitedly.

The conductor smiled warmly.

Together, they carefully placed the little star back into the lantern.

WHOOSH! 🌟
Golden light filled the sky once again.
The Magic Train happily continued its journey through the clouds.

And as Mia snuggled sleepily into her seat, she smiled softly.

Because every magical adventure becomes brighter when we help others along the way. 🚂💛

🌙 Moral
Helping others can light the way for everyone. ✨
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

🪄 Little Wizard

“Mommy… can children learn magic too?” little Emma whispered one evening. ✨🌙

Her mommy smiled gently.

“The most wonderful magic,” she whispered,
“comes from curiosity, kindness, and believing in yourself.”

Emma smiled sleepily.

And that’s where tonight’s story begins… 🪄💜

Deep inside a glowing village stood a magical school filled with bubbling potions, floating books, and sparkling lights. ✨📚

There studied a little wizard named Luna.
Luna wore a purple hat covered in tiny stars and carried a wand made from silver wood. 🌟
Every day, Luna practiced magical spells with her fluffy owl, Pip. 🦉💛
But there was one problem…
Luna’s magic didn’t always work perfectly.

Sometimes flowers exploded into glitter. 🌸✨
Sometimes her soup floated to the ceiling. 🍲
And once, she accidentally turned her boots rainbow-colored for an entire day. 🌈👢

The other students laughed gently.

Luna felt embarrassed.
“Maybe I’m not a very good wizard…” she whispered sadly.
But her teacher smiled kindly.
“The best wizards don’t become magical overnight,” he said softly.
“They keep trying.”

The next morning, Luna practiced harder than ever.

She helped clean the classroom with tiny wind spells. 🍃
She used magic to water the garden flowers. 🌺
And she even helped a frightened kitten climb down from a tall tree. 🐱✨

Little by little…
Her confidence began growing.

Then one evening, the magical school suddenly went dark.
The floating lanterns stopped glowing.
Everyone gasped nervously.

Luna took a deep breath.

“I can help.”

Carefully, she raised her wand.

A tiny sparkle appeared.

Then another…

And another… ✨

Soon, warm glowing lights filled the entire school once again.

Everyone clapped happily.

“You did it!” cheered Pip proudly.

Luna smiled brightly.
Because she finally understood something important:
Real magic isn’t about being perfect.
It’s about believing in yourself and never giving up. 🪄💛

🌙 Moral
Practice, kindness, and believing in yourself can create wonderful things. ✨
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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2FF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFF4EEFF),
                            Color(0xFFFDF7FF)
                        )
                    )
                )
                .padding(16.dp)
        ) {


            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(
                        x = 28.dp,
                        y = (-18).dp
                    )
                    .size(255.dp)
            ){

                Image(
                    painter = painterResource(id = R.drawable.boy),
                    contentDescription = "Story Boy",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillHeight
                )

            }

            Column {
                Text(
                    text = "Let’s create\na story for\nyour child",
                    fontSize = 28.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF26145C)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tell me what your child\nis interested in today!",
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF7E719F)
                )

                Spacer(modifier = Modifier.height(16.dp))

                PromptInputCard(
                    prompt = prompt,
                    onPromptChange = onPromptChange
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onGenerateClick,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(28.dp),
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
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF8B6DFF),
                                        Color(0xFFC07CFF),
                                        Color(0xFF6E7DFF)
                                    )
                                ),
                                RoundedCornerShape(28.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = Color.White
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "⭐", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Generate Story",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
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
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = Color(0xFFE9DFFF)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "👧", fontSize = 25.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "My child wants a story about...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF26145C),
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(5.dp))

                BasicTextField(
                    value = prompt,
                    onValueChange = onPromptChange,
                    textStyle = TextStyle(
                        color = PurpleText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (prompt.isBlank()) {
                            Text(
                                text = "Enter your child’s interests here...",
                                fontSize = 13.sp,
                                color = PurpleSub
                            )
                        }
                        innerTextField()
                    }
                )
            }

            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = Color(0xFFF0E7FF)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Next",
                        tint = PurpleSoft,
                        modifier = Modifier.size(24.dp)
                    )
                }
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





