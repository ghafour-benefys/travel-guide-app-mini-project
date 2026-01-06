package com.ghafour.marrakechguide.data.local

import com.ghafour.marrakechguide.data.model.Category
import com.ghafour.marrakechguide.data.model.Experience
import com.ghafour.marrakechguide.data.model.Place
import com.ghafour.marrakechguide.data.model.Video
import com.ghafour.marrakechguide.data.repository.AuthRepository
import com.ghafour.marrakechguide.data.repository.CategoryRepository
import com.ghafour.marrakechguide.data.repository.ExperienceRepository
import com.ghafour.marrakechguide.data.repository.PlaceRepository
import com.ghafour.marrakechguide.data.repository.VideoRepository
import kotlinx.coroutines.flow.first

class DataSeeder(
    private val categoryRepository: CategoryRepository,
    private val placeRepository: PlaceRepository,
    private val experienceRepository: ExperienceRepository,
    private val videoRepository: VideoRepository,
    private val authRepository: AuthRepository? = null
) {
    suspend fun seedData() {
        // Seed test user FIRST (before checking categories)
        authRepository?.let {
            try {
                // Check if user already exists
                val existingUser = it.getUserByEmail("test@marrakech.com")
                if (existingUser == null) {
                    val testUserResult = it.signUp(
                        name = "Test User",
                        email = "test@marrakech.com",
                        password = "test123",
                        country = "Morocco",
                        language = "en",
                        interests = listOf("culture", "food", "shopping")
                    )
                    testUserResult.onSuccess {
                        android.util.Log.d("DataSeeder", "Test user created successfully")
                    }.onFailure { error ->
                        android.util.Log.e("DataSeeder", "Failed to create test user: ${error.message}")
                    }
                } else {
                    android.util.Log.d("DataSeeder", "Test user already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("DataSeeder", "Error creating test user: ${e.message}")
            }
        }

        // Check if data already exists
        val existingCategories = categoryRepository.getAllCategories().first()
        if (existingCategories.isNotEmpty()) {
            return // Data already seeded
        }

        // Seed Categories
        val categories = listOf(
            Category(id = "cat_attractions", name = "Attractions", nameFr = "Attractions"),
            Category(id = "cat_food", name = "Food & Restaurants", nameFr = "Nourriture & Restaurants"),
            Category(id = "cat_souks", name = "Souks", nameFr = "Souks"),
            Category(id = "cat_museums", name = "Museums", nameFr = "Musées"),
            Category(id = "cat_riads", name = "Riads", nameFr = "Riads"),
            Category(id = "cat_experiences", name = "Experiences", nameFr = "Expériences"),
            Category(id = "cat_culture", name = "Culture", nameFr = "Culture"),
            Category(id = "cat_nature", name = "Nature", nameFr = "Nature"),
            Category(id = "cat_shopping", name = "Shopping", nameFr = "Shopping")
        )
        categoryRepository.insertCategories(categories)

        // Seed Places
        val places = listOf(
            Place(
                id = "place_jemaa_elfnaa",
                name = "Jemaa el-Fnaa",
                nameFr = "Jemaa el-Fnaa",
                categoryId = "cat_attractions",
                descriptionShort = "The main square and market place in Marrakech's medina quarter",
                descriptionShortFr = "La place principale et le marché du quartier médina de Marrakech",
                descriptionLong = "Jemaa el-Fnaa is a square and market place in Marrakech's medina quarter. It remains the main square of Marrakech, used by locals and tourists. During the day it is predominantly occupied by orange juice stalls, snake charmers, and people with monkeys. As the day progresses, the entertainment on offer changes: the snake charmers depart, and in the evening the square becomes more crowded, with Chleuh dancing-boys, story-tellers, magicians, and peddlers of traditional medicines.",
                descriptionLongFr = "Jemaa el-Fnaa est une place et un marché du quartier médina de Marrakech. Elle reste la place principale de Marrakech, utilisée par les locaux et les touristes.",
                photos = listOf("https://images.unsplash.com/photo-1539650116574-75c0c6d73a6e?w=800"),
                lat = 31.6258,
                lng = -7.9891,
                address = "Jemaa el-Fnaa, Marrakech 40000, Morocco",
                addressFr = "Jemaa el-Fnaa, Marrakech 40000, Maroc",
                openingHours = "Open 24 hours",
                priceLevel = 0,
                entryFee = "Free",
                tags = listOf("historic", "culture", "market", "photography"),
                ratingAvg = 4.5,
                ratingCount = 1250
            ),
            Place(
                id = "place_bahia_palace",
                name = "Bahia Palace",
                nameFr = "Palais Bahia",
                categoryId = "cat_attractions",
                descriptionShort = "A nineteenth-century palace in Marrakech",
                descriptionShortFr = "Un palais du XIXe siècle à Marrakech",
                descriptionLong = "The Bahia Palace is a nineteenth-century palace in Marrakech, Morocco. The palace was built in the late 19th century, intended to be the greatest palace of its time. The name means 'brilliance'. As in other buildings of the period in other countries, it was intended to capture the essence of the Islamic and Moroccan style.",
                descriptionLongFr = "Le Palais Bahia est un palais du XIXe siècle à Marrakech, au Maroc.",
                photos = listOf("https://images.unsplash.com/photo-1597212618440-806262de4f6b?w=800"),
                lat = 31.6194,
                lng = -7.9786,
                address = "Avenue Imam El Ghazali, Marrakech 40000, Morocco",
                addressFr = "Avenue Imam El Ghazali, Marrakech 40000, Maroc",
                openingHours = "9:00 AM - 5:00 PM",
                priceLevel = 2,
                entryFee = "70 MAD",
                tags = listOf("historic", "architecture", "culture"),
                ratingAvg = 4.3,
                ratingCount = 890
            ),
            Place(
                id = "place_koutoubia",
                name = "Koutoubia Mosque",
                nameFr = "Mosquée Koutoubia",
                categoryId = "cat_attractions",
                descriptionShort = "The largest mosque in Marrakech",
                descriptionShortFr = "La plus grande mosquée de Marrakech",
                descriptionLong = "The Koutoubia Mosque is the largest mosque in Marrakech, Morocco. The mosque's minaret is 77 metres (253 ft) in height and includes a spire and orbs. It was completed under the reign of the Almohad Caliph Yaqub al-Mansur (1184-1199).",
                descriptionLongFr = "La mosquée Koutoubia est la plus grande mosquée de Marrakech, au Maroc.",
                photos = listOf("https://images.pexels.com/photos/29714371/pexels-photo-29714371.png"),
                lat = 31.6239,
                lng = -7.9936,
                address = "Avenue Mohammed VI, Marrakech 40000, Morocco",
                addressFr = "Avenue Mohammed VI, Marrakech 40000, Maroc",
                openingHours = "Open for prayer (non-Muslims can view from outside)",
                priceLevel = 0,
                entryFee = "Free (exterior view)",
                tags = listOf("religious", "historic", "architecture"),
                ratingAvg = 4.7,
                ratingCount = 2100
            ),
            Place(
                id = "place_le_jardin",
                name = "Le Jardin Secret",
                nameFr = "Le Jardin Secret",
                categoryId = "cat_nature",
                descriptionShort = "A historic riad garden in the medina",
                descriptionShortFr = "Un jardin de riad historique dans la médina",
                descriptionLong = "Le Jardin Secret is a historic riad garden in the medina of Marrakech. The garden has been restored and opened to the public, featuring both an Islamic garden and an exotic garden.",
                descriptionLongFr = "Le Jardin Secret est un jardin de riad historique dans la médina de Marrakech.",
                photos = listOf("https://images.pexels.com/photos/35179854/pexels-photo-35179854.jpeg"),
                lat = 31.6250,
                lng = -7.9875,
                address = "121 Rue Mouassine, Marrakech 40000, Morocco",
                addressFr = "121 Rue Mouassine, Marrakech 40000, Maroc",
                openingHours = "9:30 AM - 6:30 PM",
                priceLevel = 2,
                entryFee = "50 MAD",
                tags = listOf("nature", "garden", "peaceful"),
                ratingAvg = 4.4,
                ratingCount = 650
            ),
            Place(
                id = "place_nomad",
                name = "Nomad Restaurant",
                nameFr = "Restaurant Nomad",
                categoryId = "cat_food",
                descriptionShort = "Modern Moroccan cuisine with a rooftop terrace",
                descriptionShortFr = "Cuisine marocaine moderne avec terrasse sur le toit",
                descriptionLong = "Nomad offers modern Moroccan cuisine in a stylish setting with a rooftop terrace offering views over the medina.",
                descriptionLongFr = "Nomad propose une cuisine marocaine moderne dans un cadre élégant avec une terrasse sur le toit offrant une vue sur la médina.",
                photos = listOf("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800"),
                lat = 31.6258,
                lng = -7.9889,
                address = "1 Derb Aarjane, Marrakech 40000, Morocco",
                addressFr = "1 Derb Aarjane, Marrakech 40000, Maroc",
                openingHours = "12:00 PM - 11:00 PM",
                priceLevel = 3,
                entryFee = null,
                tags = listOf("food", "rooftop", "modern"),
                ratingAvg = 4.6,
                ratingCount = 1200
            ),
            // More places for different categories
            Place(
                id = "place_souk_semmarine",
                name = "Souk Semmarine",
                nameFr = "Souk Semmarine",
                categoryId = "cat_souks",
                descriptionShort = "The main souk in Marrakech's medina, famous for leather goods and traditional crafts",
                descriptionShortFr = "Le souk principal de la médina de Marrakech, célèbre pour les articles en cuir et l'artisanat traditionnel",
                descriptionLong = "Souk Semmarine is the main souk in Marrakech's medina, stretching from Jemaa el-Fnaa. It's famous for leather goods, traditional crafts, and vibrant atmosphere. Perfect for shopping and experiencing local culture.",
                descriptionLongFr = "Souk Semmarine est le souk principal de la médina de Marrakech, s'étendant depuis Jemaa el-Fnaa. Il est célèbre pour les articles en cuir, l'artisanat traditionnel et l'atmosphère animée.",
                photos = listOf("https://images.pexels.com/photos/21614548/pexels-photo-21614548.jpeg"),
                lat = 31.6265,
                lng = -7.9885,
                address = "Souk Semmarine, Marrakech 40000, Morocco",
                addressFr = "Souk Semmarine, Marrakech 40000, Maroc",
                openingHours = "9:00 AM - 8:00 PM",
                priceLevel = 1,
                entryFee = "Free",
                tags = listOf("shopping", "souks", "crafts"),
                ratingAvg = 4.4,
                ratingCount = 890
            ),
            Place(
                id = "place_marrakech_museum",
                name = "Musée de Marrakech",
                nameFr = "Musée de Marrakech",
                categoryId = "cat_museums",
                descriptionShort = "Museum showcasing Moroccan art and culture in a beautiful 19th-century palace",
                descriptionShortFr = "Musée présentant l'art et la culture marocains dans un magnifique palais du XIXe siècle",
                descriptionLong = "The Marrakech Museum is housed in the Dar Menebhi Palace, a beautiful 19th-century building. It showcases Moroccan art, including contemporary and traditional works, as well as historical artifacts and cultural exhibits.",
                descriptionLongFr = "Le Musée de Marrakech est installé dans le palais Dar Menebhi, un magnifique bâtiment du XIXe siècle. Il présente l'art marocain, y compris des œuvres contemporaines et traditionnelles, ainsi que des artefacts historiques.",
                photos = listOf("https://images.pexels.com/photos/12675074/pexels-photo-12675074.jpeg"),
                lat = 31.6250,
                lng = -7.9870,
                address = "Place Ben Youssef, Marrakech 40000, Morocco",
                addressFr = "Place Ben Youssef, Marrakech 40000, Maroc",
                openingHours = "9:00 AM - 6:30 PM",
                priceLevel = 2,
                entryFee = "50 MAD",
                tags = listOf("museum", "art", "culture", "history"),
                ratingAvg = 4.3,
                ratingCount = 560
            ),
            Place(
                id = "place_riad_el_arouss",
                name = "Riad El Arouss",
                nameFr = "Riad El Arouss",
                categoryId = "cat_riads",
                descriptionShort = "Beautiful traditional riad with stunning architecture and peaceful courtyard",
                descriptionShortFr = "Magnifique riad traditionnel avec une architecture époustouflante et une cour paisible",
                descriptionLong = "Riad El Arouss is a beautifully restored traditional riad featuring stunning architecture, intricate tilework, and a peaceful central courtyard with a fountain. Experience authentic Moroccan hospitality in this hidden gem.",
                descriptionLongFr = "Riad El Arouss est un riad traditionnel magnifiquement restauré avec une architecture époustouflante, des carreaux complexes et une cour centrale paisible avec une fontaine.",
                photos = listOf("https://images.pexels.com/photos/31356126/pexels-photo-31356126.png"),
                lat = 31.6240,
                lng = -7.9860,
                address = "Derb El Arsa, Marrakech 40000, Morocco",
                addressFr = "Derb El Arsa, Marrakech 40000, Maroc",
                openingHours = "Open for tours",
                priceLevel = 2,
                entryFee = "30 MAD",
                tags = listOf("riad", "architecture", "traditional"),
                ratingAvg = 4.5,
                ratingCount = 320
            ),
            Place(
                id = "place_menara_gardens",
                name = "Menara Gardens",
                nameFr = "Jardins de la Ménara",
                categoryId = "cat_nature",
                descriptionShort = "Historic gardens with olive groves and a beautiful pavilion overlooking a large pool",
                descriptionShortFr = "Jardins historiques avec des oliveraies et un magnifique pavillon surplombant un grand bassin",
                descriptionLong = "The Menara Gardens are a historic public garden with extensive olive groves and a beautiful 19th-century pavilion. The large reflecting pool provides stunning views of the Atlas Mountains in the background.",
                descriptionLongFr = "Les jardins de la Ménara sont un jardin public historique avec de vastes oliveraies et un magnifique pavillon du XIXe siècle.",
                photos = listOf("https://images.pexels.com/photos/15360685/pexels-photo-15360685.jpeg"),
                lat = 31.6100,
                lng = -8.0100,
                address = "Avenue de la Ménara, Marrakech 40000, Morocco",
                addressFr = "Avenue de la Ménara, Marrakech 40000, Maroc",
                openingHours = "8:00 AM - 7:00 PM",
                priceLevel = 0,
                entryFee = "Free",
                tags = listOf("nature", "garden", "peaceful", "historic"),
                ratingAvg = 4.2,
                ratingCount = 750
            ),
            Place(
                id = "place_cafe_arabe",
                name = "Café Arabe",
                nameFr = "Café Arabe",
                categoryId = "cat_food",
                descriptionShort = "Elegant rooftop restaurant serving Moroccan and Italian cuisine",
                descriptionShortFr = "Élégant restaurant sur le toit servant une cuisine marocaine et italienne",
                descriptionLong = "Café Arabe offers a unique fusion of Moroccan and Italian cuisine in an elegant setting. The rooftop terrace provides stunning views of the medina and Atlas Mountains. Perfect for a romantic dinner or lunch.",
                descriptionLongFr = "Café Arabe offre une fusion unique de cuisine marocaine et italienne dans un cadre élégant. La terrasse sur le toit offre une vue magnifique sur la médina et les montagnes de l'Atlas.",
                photos = listOf("https://images.pexels.com/photos/3101780/pexels-photo-3101780.jpeg"),
                lat = 31.6260,
                lng = -7.9880,
                address = "184 Rue el Mouassine, Marrakech 40000, Morocco",
                addressFr = "184 Rue el Mouassine, Marrakech 40000, Maroc",
                openingHours = "12:00 PM - 11:30 PM",
                priceLevel = 3,
                entryFee = null,
                tags = listOf("food", "rooftop", "romantic"),
                ratingAvg = 4.5,
                ratingCount = 980
            ),
            Place(
                id = "place_saadian_tombs",
                name = "Saadian Tombs",
                nameFr = "Tombeaux Saadiens",
                categoryId = "cat_attractions",
                descriptionShort = "Historic royal necropolis with beautifully decorated mausoleums",
                descriptionShortFr = "Nécropole royale historique avec des mausolées magnifiquement décorés",
                descriptionLong = "The Saadian Tombs are a royal necropolis dating back to the 16th century. Discover beautifully decorated mausoleums with intricate stucco work and Italian marble. A must-see historical site in Marrakech.",
                descriptionLongFr = "Les tombeaux saadiens sont une nécropole royale datant du XVIe siècle. Découvrez des mausolées magnifiquement décorés avec un travail de stuc complexe et du marbre italien.",
                photos = listOf("https://images.pexels.com/photos/3889826/pexels-photo-3889826.jpeg"),
                lat = 31.6180,
                lng = -7.9850,
                address = "Rue de la Kasbah, Marrakech 40000, Morocco",
                addressFr = "Rue de la Kasbah, Marrakech 40000, Maroc",
                openingHours = "9:00 AM - 5:00 PM",
                priceLevel = 2,
                entryFee = "70 MAD",
                tags = listOf("historic", "architecture", "royal"),
                ratingAvg = 4.4,
                ratingCount = 1120
            )
        )
        placeRepository.insertPlaces(places)

        // Seed Experiences
        val experiences = listOf(
            Experience(
                id = "exp_cooking_class",
                title = "Moroccan Cooking Class",
                titleFr = "Cours de Cuisine Marocaine",
                description = "Master the secrets of authentic Moroccan cuisine in a beautiful riad. Learn to prepare traditional tagines, fluffy couscous, and delicate pastilla using time-honored techniques and aromatic spices. Includes a guided market visit to select fresh ingredients and a recipe booklet to recreate dishes at home.",
                descriptionFr = "Maîtrisez les secrets de la cuisine marocaine authentique dans un magnifique riad. Apprenez à préparer des tagines traditionnels, du couscous moelleux et de la délicate pastilla en utilisant des techniques ancestrales et des épices aromatiques.",
                image = "https://images.unsplash.com/photo-1556910103-1c02745aae4d?w=800",
                duration = "3 hours",
                price = "250 MAD",
                ratingAvg = 4.8,
                ratingCount = 320,
                tags = listOf("food", "culture", "hands-on", "authentic")
            ),
            Experience(
                id = "exp_atlas_mountains",
                title = "Atlas Mountains Day Trip",
                titleFr = "Excursion dans les Montagnes de l'Atlas",
                description = "Embark on an unforgettable journey through the majestic High Atlas Mountains. Explore traditional Berber villages, share mint tea with welcoming locals, and capture stunning panoramic views of snow-capped peaks. Includes authentic mountain lunch, waterfall visit, and round-trip transportation from Marrakech.",
                descriptionFr = "Partez pour un voyage inoubliable à travers les majestueuses montagnes du Haut Atlas. Explorez des villages berbères traditionnels, partagez du thé à la menthe avec des locaux accueillants et capturez des vues panoramiques époustouflantes de pics enneigés.",
                image = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800",
                duration = "Full day",
                price = "450 MAD",
                ratingAvg = 4.9,
                ratingCount = 580,
                tags = listOf("nature", "adventure", "hiking", "scenic")
            ),
            Experience(
                id = "exp_hammam",
                title = "Traditional Hammam Experience",
                titleFr = "Expérience Hammam Traditionnel",
                description = "Immerse yourself in the ancient Moroccan hammam tradition, a centuries-old ritual of purification and relaxation. Experience the complete treatment: invigorating steam bath, gentle black soap exfoliation, nourishing rhassoul clay mask, and a soothing argan oil massage. Leave feeling refreshed, renewed, and deeply relaxed.",
                descriptionFr = "Plongez-vous dans l'ancienne tradition du hammam marocain, un rituel de purification et de relaxation vieux de plusieurs siècles. Découvrez le traitement complet : bain de vapeur revigorant, gommage doux au savon noir, masque nourrissant à l'argile rhassoul et massage apaisant à l'huile d'argan.",
                image = "https://images.unsplash.com/photo-1544161515-4ab6ce6db874?w=800",
                duration = "2 hours",
                price = "180 MAD",
                ratingAvg = 4.7,
                ratingCount = 420,
                tags = listOf("wellness", "relaxation", "culture", "spa")
            ),
            Experience(
                id = "exp_sunset_camel",
                title = "Sunset Camel Ride",
                titleFr = "Balade à Dos de Chameau au Coucher du Soleil",
                description = "Embark on a magical journey through the Agafay Desert on camelback. Watch the sun set over the golden dunes, enjoy traditional Berber music around a campfire, and savor mint tea under the starlit sky. Unforgettable memories guaranteed.",
                descriptionFr = "Partez pour un voyage magique à travers le désert d'Agafay à dos de chameau. Regardez le soleil se coucher sur les dunes dorées, profitez de la musique berbère traditionnelle autour d'un feu de camp et savourez du thé à la menthe sous le ciel étoilé.",
                image = "https://images.unsplash.com/photo-1509316785289-025f5b846b35?w=800",
                duration = "2 hours",
                price = "200 MAD",
                ratingAvg = 4.6,
                ratingCount = 650,
                tags = listOf("adventure", "sunset", "desert")
            ),
            Experience(
                id = "exp_souk_tour",
                title = "Guided Souk Tour",
                titleFr = "Visite Guidée des Souks",
                description = "Navigate the labyrinthine souks of the medina with a knowledgeable local guide. Learn bargaining techniques, discover artisan workshops, and find authentic treasures. Visit spice markets, carpet weavers, and leather tanneries.",
                descriptionFr = "Naviguez dans les souks labyrinthiques de la médina avec un guide local compétent. Apprenez les techniques de négociation, découvrez les ateliers d'artisans et trouvez des trésors authentiques. Visitez les marchés aux épices, les tisserands de tapis et les tanneries.",
                image = "https://images.pexels.com/photos/31310995/pexels-photo-31310995.jpeg",
                duration = "3 hours",
                price = "150 MAD",
                ratingAvg = 4.5,
                ratingCount = 380,
                tags = listOf("shopping", "culture", "guided")
            ),
            Experience(
                id = "exp_photography",
                title = "Photography Tour",
                titleFr = "Tour Photographique",
                description = "Capture Marrakech's most photogenic spots with a professional photographer guide. Learn composition techniques while visiting hidden courtyards, vibrant markets, and architectural gems. Perfect for Instagram-worthy shots and lasting memories.",
                descriptionFr = "Capturez les endroits les plus photogéniques de Marrakech avec un guide photographe professionnel. Apprenez les techniques de composition tout en visitant des cours cachées, des marchés animés et des joyaux architecturaux.",
                image = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800",
                duration = "4 hours",
                price = "300 MAD",
                ratingAvg = 4.7,
                ratingCount = 210,
                tags = listOf("photography", "culture", "art")
            )
        )
        experienceRepository.insertExperiences(experiences)
        
        // Seed Videos
        seedVideos()
    }
    
    private suspend fun seedVideos() {
        val videos = listOf(
            // Riads Videos
            Video(
                id = "video_riad_courtyard",
                title = "Traditional Riad Courtyards",
                titleFr = "Cours de Riads Traditionnels",
                caption = "Explore the serene beauty of traditional riad courtyards with fountains and intricate tilework",
                captionFr = "Découvrez la beauté sereine des cours de riads traditionnels avec fontaines et carreaux complexes",
                thumbnailUrl = "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800",
                categoryId = "cat_riads",
                rating = 4.8,
                viewCount = 12500,
                duration = "2:45"
            ),
            Video(
                id = "video_riad_rooftop",
                title = "Rooftop Terraces & Views",
                titleFr = "Terrasses et Vues sur les Toits",
                caption = "Experience breathtaking rooftop terraces offering panoramic views of Marrakech",
                captionFr = "Découvrez des terrasses sur le toit offrant des vues panoramiques sur Marrakech",
                thumbnailUrl = "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=800",
                categoryId = "cat_riads",
                rating = 4.9,
                viewCount = 18900,
                duration = "3:20"
            ),
            Video(
                id = "video_riad_pool",
                title = "Luxurious Riad Pools",
                titleFr = "Piscines de Riads Luxueux",
                caption = "Relax in stunning pools surrounded by traditional Moroccan architecture",
                captionFr = "Détendez-vous dans des piscines magnifiques entourées d'architecture marocaine traditionnelle",
                thumbnailUrl = "https://images.unsplash.com/photo-1558618047-3c8c76ca7d13?w=800",
                categoryId = "cat_riads",
                rating = 4.7,
                viewCount = 15200,
                duration = "2:15"
            ),
            Video(
                id = "video_riad_rooms",
                title = "Elegant Riad Rooms",
                titleFr = "Chambres Élégantes de Riads",
                caption = "Step inside beautifully decorated rooms showcasing authentic Moroccan design",
                captionFr = "Entrez dans des chambres magnifiquement décorées présentant un design marocain authentique",
                thumbnailUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800",
                categoryId = "cat_riads",
                rating = 4.6,
                viewCount = 9800,
                duration = "2:50"
            ),
            
            // Shopping Videos - Marrakech Souk Shopping Tips
            Video(
                id = "video_shopping_youtube_1",
                title = "Marrakech Souk Shopping Tips: Bargaining Guide",
                titleFr = "Conseils de Shopping dans les Souks de Marrakech: Guide de Négociation",
                caption = "Learn essential bargaining techniques and shopping tips for navigating Marrakech souks like a pro",
                captionFr = "Apprenez les techniques de négociation essentielles et les conseils de shopping pour naviguer dans les souks de Marrakech comme un pro",
                thumbnailUrl = "https://img.youtube.com/vi/l7zL1g3Sv6E/maxresdefault.jpg",
                videoUrl = "https://www.youtube.com/watch?v=l7zL1g3Sv6E",
                categoryId = "cat_shopping",
                rating = 4.8,
                viewCount = 24500,
                duration = "5:30"
            ),
            Video(
                id = "video_shopping_youtube_2",
                title = "Marrakech Souk Shopping Tips: What to Buy",
                titleFr = "Conseils de Shopping dans les Souks de Marrakech: Que Acheter",
                caption = "Discover the best items to buy in Marrakech souks and how to identify authentic products",
                captionFr = "Découvrez les meilleurs articles à acheter dans les souks de Marrakech et comment identifier les produits authentiques",
                thumbnailUrl = "https://img.youtube.com/vi/VCKz9awF2EE/maxresdefault.jpg",
                videoUrl = "https://www.youtube.com/watch?v=VCKz9awF2EE",
                categoryId = "cat_shopping",
                rating = 4.7,
                viewCount = 18900,
                duration = "4:15"
            ),
            Video(
                id = "video_shopping_youtube_3",
                title = "Marrakech Souk Shopping Tips: Avoiding Scams",
                titleFr = "Conseils de Shopping dans les Souks de Marrakech: Éviter les Arnaques",
                caption = "Essential tips to avoid common scams and shop safely in Marrakech souks",
                captionFr = "Conseils essentiels pour éviter les arnaques courantes et faire du shopping en toute sécurité dans les souks de Marrakech",
                thumbnailUrl = "https://img.youtube.com/vi/7WWx2CNJwFY/maxresdefault.jpg",
                videoUrl = "https://www.youtube.com/watch?v=7WWx2CNJwFY",
                categoryId = "cat_shopping",
                rating = 4.9,
                viewCount = 31200,
                duration = "6:20"
            ),
            
            // Souks Videos
            Video(
                id = "video_souk_alleyways",
                title = "Souk Alleyways Exploration",
                titleFr = "Exploration des Ruelles des Souks",
                caption = "Navigate through the maze-like alleys of Marrakech's historic souks",
                captionFr = "Naviguez dans les ruelles labyrinthiques des souks historiques de Marrakech",
                thumbnailUrl = "https://images.unsplash.com/photo-1539650116574-75c0c6d73a6e?w=800",
                categoryId = "cat_souks",
                rating = 4.9,
                viewCount = 24500,
                duration = "5:20"
            ),
            Video(
                id = "video_souk_vendors",
                title = "Vibrant Market Vendors",
                titleFr = "Vendeurs de Marché Animés",
                caption = "Meet friendly vendors and experience the lively atmosphere of souk trading",
                captionFr = "Rencontrez des vendeurs sympathiques et découvrez l'atmosphère animée du commerce des souks",
                thumbnailUrl = "https://images.unsplash.com/photo-1556910103-1c02745aae4d?w=800",
                categoryId = "cat_souks",
                rating = 4.7,
                viewCount = 18900,
                duration = "4:00"
            ),
            Video(
                id = "video_souk_textiles",
                title = "Textiles & Fabrics",
                titleFr = "Textiles et Tissus",
                caption = "Discover colorful textiles, traditional fabrics, and handwoven rugs",
                captionFr = "Découvrez des textiles colorés, des tissus traditionnels et des tapis tissés à la main",
                thumbnailUrl = "https://images.unsplash.com/photo-1586075010923-2dd45780fb0d?w=800",
                categoryId = "cat_souks",
                rating = 4.6,
                viewCount = 13400,
                duration = "3:30"
            ),
            Video(
                id = "video_souk_lanterns",
                title = "Lanterns & Lighting",
                titleFr = "Lanternes et Éclairage",
                caption = "Admire beautiful handcrafted lanterns and traditional lighting fixtures",
                captionFr = "Admirez de belles lanternes artisanales et des luminaires traditionnels",
                thumbnailUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800",
                categoryId = "cat_souks",
                rating = 4.8,
                viewCount = 16700,
                duration = "2:45"
            ),
            Video(
                id = "video_souk_daily_life",
                title = "Daily Life in Souks",
                titleFr = "Vie Quotidienne dans les Souks",
                caption = "Experience the authentic daily life and culture of Marrakech's souks",
                captionFr = "Découvrez la vie quotidienne authentique et la culture des souks de Marrakech",
                thumbnailUrl = "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?w=800",
                categoryId = "cat_souks",
                rating = 4.9,
                viewCount = 22100,
                duration = "4:50"
            )
        )
        videoRepository.insertVideos(videos)
    }
}

