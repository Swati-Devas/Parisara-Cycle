package com.mindmatrix.togalu_gombe.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mindmatrix.togalu_gombe.data.db.dao.*
import com.mindmatrix.togalu_gombe.data.db.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Scene::class, Puppet::class, WorkshopBooking::class, CartItem::class, VideoHistory::class],
    version  = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sceneDao()          : SceneDao
    abstract fun puppetDao()         : PuppetDao
    abstract fun workshopBookingDao(): WorkshopBookingDao
    abstract fun cartItemDao()       : CartItemDao
    abstract fun videoHistoryDao()   : VideoHistoryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(context, AppDatabase::class.java, "togalu_gombe.db")
                .addCallback(PrepopulateCallback(context))
                .build()
    }

    // ── Pre-population callback ────────────────────────────────────────────
    private class PrepopulateCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(context)
                database.sceneDao().insertAll(SeedData.scenes())
                database.puppetDao().insertAll(SeedData.puppets(context))
                database.videoHistoryDao().insertAll(SeedData.videos(context))
            }
        }
    }
}

// ── Seed Data ─────────────────────────────────────────────────────────────────
object SeedData {

    // ── 12 Ramayana scenes ────────────────────────────────────────────────────
    fun scenes(): List<Scene> = listOf(
        Scene(
            playName = "Ramayana", sceneNumber = 1,
            titleEn = "The Birth of Rama",
            titleKn = "ರಾಮನ ಜನನ",
            summaryEn = "King Dasharatha of Ayodhya performs the Putrakameshti yajna to be blessed with sons. " +
                    "The divine payasam is distributed to his three queens. Queen Kaushalya gives birth to Rama, " +
                    "who is the seventh avatar of Lord Vishnu, come to rid the world of Ravana's tyranny.",
            summaryKn = "ಅಯೋಧ್ಯೆಯ ರಾಜ ದಶರಥನು ಪುತ್ರಕಾಮೇಷ್ಟಿ ಯಜ್ಞ ಮಾಡುತ್ತಾನೆ. ದೇವಿ ಪ್ರಸಾದದಿಂದ " +
                    "ಕೌಸಲ್ಯೆ ರಾಮನನ್ನು ಹೆರುತ್ತಾಳೆ. ರಾಮನು ಭಗವಾನ್ ವಿಷ್ಣುವಿನ ಸಪ್ತಮ ಅವತಾರ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 2,
            titleEn = "Rama and Vishwamitra",
            titleKn = "ರಾಮ ಮತ್ತು ವಿಶ್ವಾಮಿತ್ರ",
            summaryEn = "Sage Vishwamitra arrives at Ayodhya and asks King Dasharatha to send young Rama " +
                    "to protect his yajna from the demons Maricha and Subahu. Despite Dasharatha's reluctance, " +
                    "Rama and Lakshmana accompany the sage and successfully slay the demonesses.",
            summaryKn = "ಮಹರ್ಷಿ ವಿಶ್ವಾಮಿತ್ರ ಅಯೋಧ್ಯೆಗೆ ಬಂದು ರಾಮನನ್ನು ಕೇಳುತ್ತಾರೆ. ರಾಮ-ಲಕ್ಷ್ಮಣರು " +
                    "ರಾಕ್ಷಸರನ್ನು ಸಂಹರಿಸಿ ಯಜ್ಞ ರಕ್ಷಿಸುತ್ತಾರೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 3,
            titleEn = "Sita's Swayamvara",
            titleKn = "ಸೀತೆಯ ಸ್ವಯಂವರ",
            summaryEn = "King Janaka announces a swayamvara: whoever can string Lord Shiva's divine bow Pinaka " +
                    "shall marry his daughter Sita. Many kings fail. Rama not only strings the bow but breaks it " +
                    "with ease, winning Sita's hand and her heart.",
            summaryKn = "ರಾಜ ಜನಕ ಸ್ವಯಂವರ ಆಯೋಜಿಸುತ್ತಾನೆ. ಶಿವಧನುಸ್ಸನ್ನು ಮುರಿದ ರಾಮ ಸೀತೆಯನ್ನು " +
                    "ವಿವಾಹವಾಗುತ್ತಾನೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 4,
            titleEn = "The Exile of Rama",
            titleKn = "ರಾಮನ ವನವಾಸ",
            summaryEn = "Queen Kaikeyi, manipulated by her maid Manthara, uses her two boons from Dasharatha " +
                    "to banish Rama to the forest for 14 years and crown her son Bharata. Rama accepts the exile " +
                    "gracefully. Sita and Lakshmana insist on accompanying him into the forest.",
            summaryKn = "ಕೈಕೇಯಿ ರಾಮನನ್ನು ೧೪ ವರ್ಷ ವನವಾಸಕ್ಕೆ ಕಳಿಸಲು ಒತ್ತಾಯಿಸುತ್ತಾಳೆ. ರಾಮ, ಸೀತೆ, " +
                    "ಲಕ್ಷ್ಮಣ ವನಕ್ಕೆ ಹೊರಡುತ್ತಾರೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 5,
            titleEn = "Surpanakha and the Disfigurement",
            titleKn = "ಶೂರ್ಪಣಖ ಮತ್ತು ಮೂಗು ಕತ್ತರಿಕೆ",
            summaryEn = "Ravana's sister Surpanakha falls in love with Rama in the Dandaka forest. Rama gently " +
                    "refuses and sends her to Lakshmana. Lakshmana cuts off her nose and ears. Furious, Surpanakha " +
                    "runs to her brother Ravana in Lanka and describes the beauty of Sita, igniting Ravana's desire.",
            summaryKn = "ರಾವಣನ ತಂಗಿ ಶೂರ್ಪಣಖ ರಾಮನನ್ನು ಪ್ರೀತಿಸುತ್ತಾಳೆ. ಲಕ್ಷ್ಮಣ ಆಕೆಯ ಮೂಗು ಕತ್ತರಿಸುತ್ತಾನೆ. " +
                    "ಆಕೆ ರಾವಣನಿಗೆ ಸೀತೆಯ ಸೌಂದರ್ಯ ವರ್ಣಿಸುತ್ತಾಳೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 6,
            titleEn = "Ravana's Abduction of Sita",
            titleKn = "ರಾವಣ ಸೀತೆಯನ್ನು ಅಪಹರಿಸುವುದು",
            summaryEn = "Ravana sends Maricha as a golden deer to lure Rama away. Sita insists Rama chase it. " +
                    "When Rama is far away, Ravana disguises himself as a sage and abducts Sita. The eagle Jatayu " +
                    "fights Ravana to protect Sita but is mortally wounded.",
            summaryKn = "ರಾವಣ ಮಾಯಾ ಜಿಂಕೆ ಕಳಿಸಿ ರಾಮನನ್ನು ದೂರ ಮಾಡುತ್ತಾನೆ. ಸೀತೆಯನ್ನು ಅಪಹರಿಸುತ್ತಾನೆ. " +
                    "ಜಟಾಯು ತಡೆಯಲು ಯತ್ನಿಸಿ ಗಾಯಗೊಳ್ಳುತ್ತದೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 7,
            titleEn = "Alliance with Sugriva",
            titleKn = "ಸುಗ್ರೀವನ ಸ್ನೇಹ",
            summaryEn = "Rama meets the monkey king Sugriva on the Rishyamukha mountain. They form an alliance " +
                    "— Rama will help Sugriva regain his kingdom from his brother Vali, and Sugriva's monkey army " +
                    "will help search for Sita. Rama slays Vali from behind a tree.",
            summaryKn = "ರಾಮ ಸುಗ್ರೀವನೊಂದಿಗೆ ಮೈತ್ರಿ ಮಾಡಿಕೊಳ್ಳುತ್ತಾನೆ. ವಾಲಿಯನ್ನು ವಧಿಸಿ " +
                    "ಸೀತಾ ಶೋಧಕ್ಕೆ ವಾನರ ಸೈನ್ಯ ಸಜ್ಜಾಗುತ್ತದೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 8,
            titleEn = "Hanuman in Lanka",
            titleKn = "ಹನುಮಂತ ಲಂಕೆಯಲ್ಲಿ",
            summaryEn = "Hanuman leaps across the ocean to Lanka, finds Sita in the Ashoka grove under guard " +
                    "by demonesses. He presents Rama's ring to Sita as proof. He then wreaks havoc in Lanka, " +
                    "burns the city with his flaming tail, and returns with news of Sita.",
            summaryKn = "ಹನುಮಂತ ಸಾಗರ ದಾಟಿ ಲಂಕೆ ತಲುಪುತ್ತಾನೆ. ಸೀತೆಗೆ ರಾಮನ ಉಂಗುರ ನೀಡುತ್ತಾನೆ. " +
                    "ಲಂಕೆ ಸುಟ್ಟು ಹಿಂದಿರುಗುತ್ತಾನೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 9,
            titleEn = "Building the Bridge to Lanka",
            titleKn = "ಸೇತು ನಿರ್ಮಾಣ",
            summaryEn = "Rama prays to the Ocean God to allow safe passage. The monkey engineers Nala and Nila " +
                    "lead the army in building a 100-yojana bridge of stones across the sea. Each stone floats " +
                    "because Rama's name is inscribed on it. The army marches into Lanka.",
            summaryKn = "ರಾಮ ಸಮುದ್ರ ದೇವರಿಗೆ ಪ್ರಾರ್ಥಿಸುತ್ತಾನೆ. ನಲ-ನೀಲರ ನೇತೃತ್ವದಲ್ಲಿ ಸೇತು " +
                    "ನಿರ್ಮಾಣವಾಗಿ ವಾನರ ಸೈನ್ಯ ಲಂಕೆ ಪ್ರವೇಶಿಸುತ್ತದೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 10,
            titleEn = "The War — Rama vs Ravana",
            titleKn = "ರಾಮ-ರಾವಣ ಯುದ್ಧ",
            summaryEn = "A fierce battle ensues. Ravana's brothers and sons fall one by one. Ravana himself " +
                    "enters battle on his chariot. The divine Indra sends his own chariot for Rama. " +
                    "Rama uses the Brahmastra given by sage Agastya to finally slay Ravana, ending his reign of terror.",
            summaryKn = "ಭೀಕರ ಯುದ್ಧ ನಡೆಯುತ್ತದೆ. ರಾಮ ಅಗಸ್ತ್ಯ ಮಹರ್ಷಿ ನೀಡಿದ ಬ್ರಹ್ಮಾಸ್ತ್ರದಿಂದ " +
                    "ರಾವಣನನ್ನು ವಧಿಸುತ್ತಾನೆ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 11,
            titleEn = "Sita's Fire Test",
            titleKn = "ಸೀತೆಯ ಅಗ್ನಿ ಪರೀಕ್ಷೆ",
            summaryEn = "To establish her purity, Sita enters a raging fire. Agni, the fire god, brings her " +
                    "out unscathed and declares her purity. This Agni Pariksha is one of the most emotionally " +
                    "charged scenes in all of Togalu Gombeyaata performances.",
            summaryKn = "ಸೀತೆ ಅಗ್ನಿ ಪ್ರವೇಶಿಸುತ್ತಾಳೆ. ಅಗ್ನಿ ದೇವ ಆಕೆಯ ಪಾವಿತ್ರ್ಯ ಘೋಷಿಸುತ್ತಾನೆ. " +
                    "ಈ ದೃಶ್ಯ ತೊಗಲು ಗೊಂಬೆಯಾಟದ ಅತ್ಯಂತ ಭಾವಪೂರ್ಣ ಭಾಗ."
        ),
        Scene(
            playName = "Ramayana", sceneNumber = 12,
            titleEn = "The Victorious Return to Ayodhya",
            titleKn = "ಅಯೋಧ್ಯೆಗೆ ಹಿಂದಿರುಗುವಿಕೆ",
            summaryEn = "After 14 years of exile and victory over Ravana, Rama, Sita, and Lakshmana return " +
                    "to Ayodhya on the Pushpaka vimana. The entire city is lit with lamps — this is the origin " +
                    "of Deepavali. Bharata places Rama's sandals on the throne and surrenders the kingdom. " +
                    "Ram Rajya begins.",
            summaryKn = "೧೪ ವರ್ಷ ವನವಾಸ ಮುಗಿಸಿ ರಾಮ-ಸೀತೆ ಅಯೋಧ್ಯೆಗೆ ಮರಳುತ್ತಾರೆ. ದೀಪಾವಳಿ " +
                    "ಆಚರಣೆ ಪ್ರಾರಂಭವಾಗುತ್ತದೆ. ರಾಮ ರಾಜ್ಯ ಪ್ರಾರಂಭ."
        )
    )

    // ── Puppet characters ─────────────────────────────────────────────────────
    fun puppets(context: Context): List<Puppet> {
        // We reference drawable resource IDs by name at runtime
        fun drawableId(name: String) =
            context.resources.getIdentifier(name, "drawable", context.packageName)
        fun rawId(name: String) =
            context.resources.getIdentifier(name, "raw", context.packageName)

        return listOf(
            Puppet(
                nameEn = "Rama – The Ideal King",
                nameKn = "ರಾಮ – ಆದರ್ಶ ರಾಜ",
                descriptionEn = "Rama is the seventh avatar of Lord Vishnu and the embodiment of Dharma. " +
                        "In Togalu Gombeyaata, his puppet is carved with an upright posture, a bow in hand, " +
                        "and a serene face. The perforations on his dhoti depict lotus motifs, symbolising " +
                        "purity. He represents the ideal son, husband, and king.",
                descriptionKn = "ರಾಮ ವಿಷ್ಣುವಿನ ಸಪ್ತಮ ಅವತಾರ ಮತ್ತು ಧರ್ಮದ ಸಾಕಾರ. ಚರ್ಮದ ಗೊಂಬೆಯಲ್ಲಿ " +
                        "ಕಮಲ ಕೊರೆತಗಳು ಪಾವಿತ್ರ್ಯ ಸಂಕೇತಿಸುತ್ತವೆ.",
                imageResId = drawableId("puppet_rama"),
                audioResId = rawId("audio_rama"),
                price = 850.0
            ),
            Puppet(
                nameEn = "Sita – Goddess of the Earth",
                nameKn = "ಸೀತೆ – ಭೂಮಿ ದೇವಿ",
                descriptionEn = "Sita is the daughter of the Earth and of King Janaka. She represents patience, " +
                        "devotion, and strength. Her puppet is distinguished by an elaborate saree pattern " +
                        "with fine perforations showing floral vines. Sita's unwavering courage during exile " +
                        "makes her one of the most beloved characters in Indian mythology.",
                descriptionKn = "ಸೀತೆ ಭೂಮಿ ಮತ್ತು ರಾಜ ಜನಕನ ಪುತ್ರಿ. ತಾಳ್ಮೆ, ಭಕ್ತಿ, ಧೈರ್ಯದ ಸಂಕೇತ. " +
                        "ಹೂ ಬಳ್ಳಿ ಕೊರೆತಗಳಿಂದ ಸಿಂಗರಿಸಲಾದ ಸೀರೆಯ ಗೊಂಬೆ.",
                imageResId = drawableId("puppet_sita"),
                audioResId = rawId("audio_sita"),
                price = 799.0
            ),
            Puppet(
                nameEn = "Lakshmana – The Devoted Brother",
                nameKn = "ಲಕ್ಷ್ಮಣ – ಸಮರ್ಪಿತ ಸಹೋದರ",
                descriptionEn = "Lakshmana is Rama's inseparable younger brother, an avatar of Shesha Naga. " +
                        "He chose 14 years of exile without a moment's hesitation to serve his brother. " +
                        "His puppet is depicted holding a bow, eyes wide and alert, guarding Rama and Sita. " +
                        "He symbolises loyalty and sacrifice.",
                descriptionKn = "ಲಕ್ಷ್ಮಣ ರಾಮನ ತಮ್ಮ, ಶೇಷ ನಾಗನ ಅವತಾರ. ನಿಷ್ಠೆ ಮತ್ತು ತ್ಯಾಗದ ಸಂಕೇತ. " +
                        "ಗೊಂಬೆಯಲ್ಲಿ ಬಿಲ್ಲು ಹಿಡಿದು ಕಾವಲಿರುತ್ತಾನೆ.",
                imageResId = drawableId("puppet_lakshmana"),
                audioResId = rawId("audio_lakshmana"),
                price = 750.0
            ),
            Puppet(
                nameEn = "Hanuman – The Mighty Devotee",
                nameKn = "ಹನುಮಂತ – ಭಕ್ತ ಶಿರೋಮಣಿ",
                descriptionEn = "Hanuman is the son of the wind god Vayu and an ardent devotee of Rama. " +
                        "His puppet is the largest in the set — a powerful monkey form with an extended tail " +
                        "and folded palms. The perforations show flames along the tail edges, referencing " +
                        "the burning of Lanka. He represents devotion, strength, and selfless service.",
                descriptionKn = "ಹನುಮಂತ ವಾಯು ದೇವರ ಪುತ್ರ ಮತ್ತು ರಾಮನ ಭಕ್ತ ಶಿರೋಮಣಿ. ಉರಿಯುವ ಬಾಲ " +
                        "ಕೊರೆತಗಳಿಂದ ಸಿಂಗರಿಸಲಾದ ದೊಡ್ಡ ಗೊಂಬೆ.",
                imageResId = drawableId("puppet_hanuman"),
                audioResId = rawId("audio_hanuman"),
                price = 999.0
            ),
            Puppet(
                nameEn = "Ravana – The Ten-Headed Demon King",
                nameKn = "ರಾವಣ – ದಶಮುಖ ರಾಕ್ಷಸ ರಾಜ",
                descriptionEn = "Ravana is the king of Lanka and the primary antagonist. His puppet features " +
                        "ten heads arranged in a dramatic fan formation, each expressing a different emotion. " +
                        "His ten heads symbolise the six senses and the four Vedas — ironically, Ravana was " +
                        "a great scholar. He represents unchecked ego and the consequences of misusing knowledge.",
                descriptionKn = "ರಾವಣ ಲಂಕೆಯ ರಾಜ. ಹತ್ತು ತಲೆಗಳ ಗೊಂಬೆ ವಿವಿಧ ಭಾವಗಳನ್ನು ತೋರಿಸುತ್ತದೆ. " +
                        "ಹತ್ತು ತಲೆಗಳು ಅಹಂಕಾರ ಮತ್ತು ಜ್ಞಾನದ ದುರ್ಬಳಕೆಯ ಸಂಕೇತ.",
                imageResId = drawableId("puppet_ravana"),
                audioResId = rawId("audio_ravana"),
                price = 1299.0
            ),
            Puppet(
                nameEn = "Kumbhakarna – The Sleeping Giant",
                nameKn = "ಕುಂಭಕರ್ಣ – ನಿದ್ರೆಯ ದೈತ್ಯ",
                descriptionEn = "Kumbhakarna is Ravana's giant brother, cursed to sleep for six months at a time. " +
                        "When awakened for war, he was honest enough to tell Ravana he was wrong — yet still " +
                        "fought out of brotherly duty. His puppet is the most massive of all, with exaggerated " +
                        "proportions. He symbolises conflicted loyalty and the tragedy of serving wrong causes.",
                descriptionKn = "ಕುಂಭಕರ್ಣ ರಾವಣನ ಸಹೋದರ, ಆರು ತಿಂಗಳು ನಿದ್ರಿಸುವ ದೈತ್ಯ. ಅತ್ಯಂತ ದೊಡ್ಡ ಗೊಂಬೆ. " +
                        "ತಪ್ಪು ಕಾರಣಕ್ಕೆ ನಿಷ್ಠೆ ತೋರಿದ ದುರಂತ ಪಾತ್ರ.",
                imageResId = drawableId("puppet_kumbhakarna"),
                audioResId = rawId("audio_kumbhakarna"),
                price = 1199.0
            )
        )
    }

    // ── Video history entries ─────────────────────────────────────────────────
    fun videos(context: Context): List<VideoHistory> {
        fun rawId(name: String) =
            context.resources.getIdentifier(name, "raw", context.packageName)

        return listOf(
            VideoHistory(
                titleEn = "From Hide to Art: Selecting the Leather",
                titleKn = "ಚರ್ಮ ಆಯ್ಕೆ: ಕಲೆಯ ಮೊದಲ ಹೆಜ್ಜೆ",
                descriptionEn = "Artisans of the Nilakanthappa family in Dharwad explain how deer skin or " +
                        "goat hide is selected. Only thin, translucent hides are suitable — the puppet must " +
                        "allow lamplight to glow through its perforations on the screen.",
                descriptionKn = "ಧಾರವಾಡದ ನೀಲಕಂಠಪ್ಪ ಕುಟುಂಬದ ಕಲಾವಿದರು ಚರ್ಮ ಆಯ್ಕೆ ವಿಧಾನ ವಿವರಿಸುತ್ತಾರೆ. " +
                        "ಪಾರದರ್ಶಕ ಚರ್ಮ ಮಾತ್ರ ಸೂಕ್ತ.",
                videoResId = rawId("video_leather_selection")
            ),
            VideoHistory(
                titleEn = "The Art of Perforating: Letting Light Tell the Story",
                titleKn = "ಕೊರೆಯುವ ಕಲೆ: ಬೆಳಕಿನ ಕಥೆ",
                descriptionEn = "This clip shows the intricate process of perforating the leather puppet " +
                        "using iron chisels of different shapes. Each perforation is deliberate — diamond " +
                        "shapes for jewellery, circular dots for skin texture, vine patterns for clothing. " +
                        "A single puppet can take over 20 hours to perforate.",
                descriptionKn = "ವಿವಿಧ ಆಕಾರದ ಉಳಿಗಳಿಂದ ಚರ್ಮ ಕೊರೆಯುವ ಪ್ರಕ್ರಿಯೆ ತೋರಿಸಲಾಗಿದೆ. " +
                        "ಒಂದು ಗೊಂಬೆ ಕೊರೆಯಲು ೨೦ ಗಂಟೆಗಳಿಗಿಂತ ಹೆಚ್ಚು ಸಮಯ ಬೇಕು.",
                videoResId = rawId("video_perforation")
            ),
            VideoHistory(
                titleEn = "Natural Dyes: Colouring the Shadow",
                titleKn = "ನೈಸರ್ಗಿಕ ಬಣ್ಣ: ಛಾಯೆಗೆ ಬಣ್ಣ",
                descriptionEn = "Traditional Togalu Gombe puppets are painted with natural vegetable dyes — " +
                        "turmeric for yellow, indigo for blue, vermilion for red. Though the audience sees " +
                        "only shadows, coloured puppets are considered auspicious and are used in ritual " +
                        "performances. Modern performances sometimes use coloured backlights to project " +
                        "the hues onto the screen.",
                descriptionKn = "ಅರಿಶಿಣ, ಇಂಡಿಗೋ, ಕುಂಕುಮದಂತಹ ನೈಸರ್ಗಿಕ ಬಣ್ಣಗಳಿಂದ ಗೊಂಬೆ ರಂಗಿಸಲಾಗುತ್ತದೆ. " +
                        "ಬಣ್ಣದ ಗೊಂಬೆ ಶುಭ ಸಂಕೇತ.",
                videoResId = rawId("video_natural_dyes")
            )
        )
    }
}
