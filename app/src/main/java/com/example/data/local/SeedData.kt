package com.example.data.local

import com.example.data.model.*
import com.example.data.security.SecurityUtils

object SeedData {

    suspend fun ensureSeeded(dao: MarketplaceDao) {
        if (dao.getSettings() != null && dao.getUserByEmail("admin@africanone101.ug") != null) {
            return
        }

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        // 1. Settings
        dao.insertSettings(
            SettingsEntity(
                id = 1,
                globalCommissionRate = 0.12,
                shopCommissionRate = 0.12,
                fabricsCommissionRate = 0.10,
                craftsCommissionRate = 0.14,
                trustedSellerCommissionRate = 0.08,
                bodaKampalaFeeUgx = 10000.0,
                courierUpcountryFeeUgx = 25000.0,
                pickupPointFeeUgx = 3000.0,
                internationalBaseFeeUgx = 145000.0,
                freeDeliveryThresholdUgx = 350000.0,
                usdRate = 0.00027,
                eurRate = 0.00025,
                gbpRate = 0.00021,
                activePromoCode = "HERITAGE10",
                activePromoPercent = 10.0,
                promoStartMs = now - dayMs,
                promoEndMs = now + 90 * dayMs
            )
        )

        fun makeUser(email: String, pass: String, name: String, phone: String, role: UserRole): UserEntity {
            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPassword(pass, salt)
            return UserEntity(
                email = email,
                passwordHash = hash,
                passwordSalt = salt,
                fullName = name,
                phone = phone,
                role = role.name
            )
        }

        // 2. Seed 7 test accounts (1 Admin, 3 Verified/Trusted Sellers, 1 Pending Seller, 2 Buyers)
        val adminId = dao.insertUser(
            makeUser("admin@africanone101.ug", "Admin@101!", "Jessica Nakakande", "+256772101001", UserRole.ADMIN)
        )
        val designerId = dao.insertUser(
            makeUser("designer@africanone101.ug", "Seller@101!", "Grace Namono", "+256772202101", UserRole.SELLER)
        )
        val fabricSellerId = dao.insertUser(
            makeUser("fabrics@africanone101.ug", "Seller@101!", "Musa Kiggundu", "+256701303101", UserRole.SELLER)
        )
        val craftMakerId = dao.insertUser(
            makeUser("crafts@africanone101.ug", "Seller@101!", "Sarah Kabonesa", "+256782404101", UserRole.SELLER)
        )
        val pendingSellerId = dao.insertUser(
            makeUser("pending@africanone101.ug", "Seller@101!", "Brian Mugisha", "+256755505101", UserRole.SELLER)
        )
        val buyer1Id = dao.insertUser(
            makeUser("buyer1@africanone101.ug", "Buyer@101!", "Amina Kigozi", "+256774606101", UserRole.BUYER)
        )
        val buyer2Id = dao.insertUser(
            makeUser("buyer2@africanone101.ug", "Buyer@101!", "David Ssempijja", "+447700900101", UserRole.BUYER)
        )

        // 3. Seed Seller Profiles
        dao.insertSellerProfile(
            SellerProfileEntity(
                userId = designerId,
                shopName = "Namono Couture Atelier",
                bio = "Makerere Fashion & Industrial Art graduate crafting structured kitenge blazers, modern gomesi silhouettes, and tailored heritage wear in Kampala.",
                location = "Kamwokya, Kampala",
                category = "Designer",
                status = SellerStatus.VERIFIED.name,
                momoNumber = "+256772202101",
                studentIdOrSchool = "Makerere University - MTSIFA",
                idDocumentUri = "verified_nin_ug_namono",
                samplePhotoUris = "hero,atelier",
                printMeaning = "Our signature Sunburst Kitenge honors royal resilience, unity, and rising East African creativity.",
                isFeatured = true,
                isDesignerOfMonth = true,
                isNewCreatorSpotlight = false,
                ratingAvg = 4.9,
                completedOrders = 28
            )
        )

        dao.insertSellerProfile(
            SellerProfileEntity(
                userId = fabricSellerId,
                shopName = "Kikuubo Heritage Textiles",
                bio = "Direct source for authentic 100% cotton Ugandan Kitenge, Nigerian Ankara wax prints, Ghanaian Kente weaves, and traditional Masaka bark cloth.",
                location = "Kikuubo & Nakasero, Kampala",
                category = "Fabric Seller",
                status = SellerStatus.TRUSTED.name,
                momoNumber = "+256701303101",
                idDocumentUri = "verified_nin_ug_kiggundu",
                samplePhotoUris = "fabrics",
                fabricType = "Wax Cotton Kitenge, Kente, Bark Cloth",
                unitSize = "Yard / 6-Yard Piece / 12-Yard Roll",
                printOrigin = "Kampala, Jinja, Accra & Lagos",
                printMeaning = "Geometric gold medallions symbolize wisdom and generational wealth across East and West Africa.",
                isFeatured = true,
                isDesignerOfMonth = false,
                isNewCreatorSpotlight = false,
                ratingAvg = 4.95,
                completedOrders = 74
            )
        )

        dao.insertSellerProfile(
            SellerProfileEntity(
                userId = craftMakerId,
                shopName = "Rwenzori Artisan Guild",
                bio = "Women-led artisan cooperative creating hand-beaded Maasai-inspired collars, Tooro raffia baskets, Ankole horn & brass jewellery, and hand-tooled leather.",
                location = "Fort Portal & Bugolobi, Kampala",
                category = "Craft Maker",
                status = SellerStatus.VERIFIED.name,
                momoNumber = "+256782404101",
                studentIdOrSchool = "Guild Cooperative #UG-418",
                idDocumentUri = "verified_nin_ug_kabonesa",
                samplePhotoUris = "crafts",
                printMeaning = "Diamond beadwork patterns celebrate harvest joy, sisterhood, and the Rwenzori mountain peaks.",
                isFeatured = true,
                isDesignerOfMonth = false,
                isNewCreatorSpotlight = true,
                ratingAvg = 4.85,
                completedOrders = 19
            )
        )

        dao.insertSellerProfile(
            SellerProfileEntity(
                userId = pendingSellerId,
                shopName = "Entebbe Stitch Studio",
                bio = "Emerging tailoring student studio specializing in smart-casual men's linen and kitenge pocket shirts.",
                location = "Entebbe, Wakiso",
                category = "Student Designer",
                status = SellerStatus.PENDING.name,
                momoNumber = "+256755505101",
                studentIdOrSchool = "YMCA Comprehensive Institute",
                idDocumentUri = "pending_student_id_brian",
                samplePhotoUris = "atelier,hero",
                printMeaning = "Minimalist geometric trims designed for modern Kampala professionals.",
                isFeatured = false,
                isDesignerOfMonth = false,
                isNewCreatorSpotlight = true,
                ratingAvg = 0.0,
                completedOrders = 0
            )
        )

        // 4. Seed 18 Sample Products across SHOP (6), FABRICS (6), CRAFTS (6)
        suspend fun addProduct(
            p: ProductEntity,
            drawableKey: String,
            fabricDetail: FabricDetailEntity? = null
        ): Long {
            val pid = dao.insertProduct(p)
            dao.insertProductImage(
                ProductImageEntity(
                    productId = pid,
                    imageUri = "",
                    drawableKey = drawableKey,
                    sortOrder = 0
                )
            )
            if (fabricDetail != null) {
                dao.insertFabricDetail(fabricDetail.copy(productId = pid))
            }
            return pid
        }

        // --- SHOP (6 products) ---
        val p1 = addProduct(
            ProductEntity(
                sellerId = designerId,
                title = "Kampala Gold-Trim Kitenge Blazer",
                description = "Tailored structured blazer in rich burnt-orange and indigo Ugandan kitenge with satin gold lapel piping. Ideal for office, weddings, and diaspora galas.",
                section = MarketplaceSection.SHOP.name,
                category = "Women",
                occasion = "Office",
                priceUgx = 240000.0,
                salePriceUgx = 215000.0,
                saleStartMs = now - dayMs,
                saleEndMs = now + 30 * dayMs,
                sizes = "S,M,L,XL,Plus,Custom",
                material = "100% Cotton Kitenge & Gold Satin Lining",
                stock = 12,
                isMadeToOrder = true,
                turnaroundDays = 5,
                location = "Kamwokya, Kampala",
                isFeatured = true,
                completeLookGroup = "KAMPALA_ROYAL_LOOK",
                ratingAvg = 4.9,
                reviewCount = 2
            ),
            drawableKey = "hero"
        )

        addProduct(
            ProductEntity(
                sellerId = designerId,
                title = "Nile Empress Draped Maxi Gown",
                description = "Floor-sweeping asymmetric kitenge gown crafted for Kwanjula introductions and evening weddings. Includes hidden side pockets and custom bust fit.",
                section = MarketplaceSection.SHOP.name,
                category = "Women",
                occasion = "Introductions",
                priceUgx = 320000.0,
                sizes = "S,M,L,XL,Plus 2XL,Custom",
                material = "Premium Wax Print Cotton",
                stock = 6,
                isMadeToOrder = true,
                turnaroundDays = 7,
                location = "Kamwokya, Kampala",
                isFeatured = true,
                completeLookGroup = "SUNDAY_HERITAGE_LOOK",
                ratingAvg = 5.0,
                reviewCount = 1
            ),
            drawableKey = "atelier"
        )

        addProduct(
            ProductEntity(
                sellerId = designerId,
                title = "Kabalagala Men's Royal Tunic Set",
                description = "Two-piece tailored senator tunic and trouser set in deep obsidian cotton with hand-embroidered gold collar geometry.",
                section = MarketplaceSection.SHOP.name,
                category = "Men",
                occasion = "Weddings",
                priceUgx = 265000.0,
                sizes = "M,L,XL,XXL,Custom",
                material = "Heavyweight Cotton & Metallic Gold Thread",
                stock = 9,
                isMadeToOrder = true,
                turnaroundDays = 6,
                location = "Kamwokya, Kampala",
                isFeatured = true,
                ratingAvg = 4.8,
                reviewCount = 1
            ),
            drawableKey = "hero"
        )

        addProduct(
            ProductEntity(
                sellerId = designerId,
                title = "Little Sunbeam Kids Kitenge Duo",
                description = "Breathable matching shirt and flared skirt set for girls and boys, pre-washed for soft comfort at church, birthdays, and Christmas celebrations.",
                section = MarketplaceSection.SHOP.name,
                category = "Kids",
                occasion = "Christmas",
                priceUgx = 95000.0,
                sizes = "2-4Y,5-7Y,8-10Y,11-13Y",
                material = "Soft Combed Wax Cotton",
                stock = 18,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Kamwokya, Kampala",
                isFeatured = false,
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "atelier"
        )

        addProduct(
            ProductEntity(
                sellerId = designerId,
                title = "Plus-Size Emerald Wrap Midi Dress",
                description = "Flattering A-line wrap silhouette cut generously for curves (UK 16-24) with adjustable sash belt and crisp emerald-gold print.",
                section = MarketplaceSection.SHOP.name,
                category = "Plus Size",
                occasion = "Church",
                priceUgx = 185000.0,
                sizes = "1X,2X,3X,4X,Custom",
                material = "100% Cotton Kitenge",
                stock = 10,
                isMadeToOrder = false,
                turnaroundDays = 2,
                location = "Kamwokya, Kampala",
                isFeatured = true,
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "atelier"
        )

        addProduct(
            ProductEntity(
                sellerId = designerId,
                title = "Makerere Graduation Sash & Jacket",
                description = "Sharp cropped heritage jacket paired with a custom-woven graduation stole honoring academic excellence in black and gold.",
                section = MarketplaceSection.SHOP.name,
                category = "Men",
                occasion = "Graduation",
                priceUgx = 210000.0,
                sizes = "S,M,L,XL,Custom",
                material = "Cotton Twill & Woven Kente Trim",
                stock = 14,
                isMadeToOrder = true,
                turnaroundDays = 4,
                location = "Kamwokya, Kampala",
                isFeatured = false,
                ratingAvg = 4.8,
                reviewCount = 0
            ),
            drawableKey = "hero"
        )

        // --- FABRICS (6 products with fabric_details) ---
        val f1 = addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Kampala Sunburst Wax Kitenge",
                description = "Vibrant double-waxed 100% cotton print in burnt orange, forest green, indigo, and gold. Colorfast and crisp for structured tailoring.",
                section = MarketplaceSection.FABRICS.name,
                category = "Kitenge",
                occasion = "Introductions",
                priceUgx = 18000.0,
                sizes = "Per Yard (45\" width)",
                material = "100% Combed Cotton Wax Print",
                stock = 120,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Kikuubo, Kampala",
                isFeatured = true,
                completeLookGroup = "KAMPALA_ROYAL_LOOK",
                ratingAvg = 4.95,
                reviewCount = 1
            ),
            drawableKey = "fabrics",
            fabricDetail = FabricDetailEntity(
                productId = 0,
                unitType = FabricUnitType.YARD.name,
                minOrderUnits = 2,
                swatchAvailable = true,
                swatchPriceUgx = 4000.0,
                printOrigin = "Jinja & Kampala, Uganda",
                widthInches = 45
            )
        )

        addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Royal Ashanti Gold Kente Weave (6 Yds)",
                description = "Authentic ceremonial geometric print sold as a full 6-yard piece, ideal for traditional introductions, weddings, and graduation stoles.",
                section = MarketplaceSection.FABRICS.name,
                category = "Kente",
                occasion = "Weddings",
                priceUgx = 135000.0,
                sizes = "6-Yard Piece",
                material = "Heavy Cotton Jacquard Print",
                stock = 40,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Kikuubo, Kampala",
                isFeatured = true,
                completeLookGroup = "SUNDAY_HERITAGE_LOOK",
                ratingAvg = 5.0,
                reviewCount = 0
            ),
            drawableKey = "fabrics",
            fabricDetail = FabricDetailEntity(
                productId = 0,
                unitType = FabricUnitType.PIECE_6_YARDS.name,
                minOrderUnits = 1,
                swatchAvailable = true,
                swatchPriceUgx = 5000.0,
                printOrigin = "Kumasi Heritage Looms, Ghana",
                widthInches = 46
            )
        )

        addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Buganda Lubugo Hand-Beaten Bark Cloth",
                description = "UNESCO-recognized Ugandan fig-tree bark cloth in rich terracotta-earth texture. Prized for couture accents, accessories, and wall art.",
                section = MarketplaceSection.FABRICS.name,
                category = "Bark Cloth",
                occasion = "Weddings",
                priceUgx = 45000.0,
                sizes = "Per Yard Sheet",
                material = "Natural Mutuba Fig Bark",
                stock = 35,
                isMadeToOrder = false,
                turnaroundDays = 2,
                location = "Masaka & Kampala",
                isFeatured = true,
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "fabrics",
            fabricDetail = FabricDetailEntity(
                productId = 0,
                unitType = FabricUnitType.YARD.name,
                minOrderUnits = 1,
                swatchAvailable = true,
                swatchPriceUgx = 6000.0,
                printOrigin = "Masaka District, Uganda",
                widthInches = 38
            )
        )

        addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Lagos Gold Medallion Ankara Roll (12 Yds)",
                description = "Wholesale boutique roll of metallic-accented Ankara cotton for bridal entourages, choir uniforms, and designer collections.",
                section = MarketplaceSection.FABRICS.name,
                category = "Ankara",
                occasion = "Church",
                priceUgx = 210000.0,
                sizes = "12-Yard Full Roll",
                material = "100% Cotton Metallic Wax",
                stock = 15,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Kikuubo, Kampala",
                isFeatured = false,
                ratingAvg = 4.8,
                reviewCount = 0
            ),
            drawableKey = "fabrics",
            fabricDetail = FabricDetailEntity(
                productId = 0,
                unitType = FabricUnitType.ROLL.name,
                minOrderUnits = 1,
                swatchAvailable = true,
                swatchPriceUgx = 4500.0,
                printOrigin = "Lagos, Nigeria",
                widthInches = 45
            )
        )

        addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Indigo & Cream Mudcloth Cotton (6 Yds)",
                description = "Crisp deep-indigo geometric cloth inspired by West African Bogolan motifs, pre-shrunk for trousers, jackets, and skirts.",
                section = MarketplaceSection.FABRICS.name,
                category = "Ankara",
                occasion = "Office",
                priceUgx = 115000.0,
                sizes = "6-Yard Piece",
                material = "Woven Twill Cotton",
                stock = 28,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Nakasero, Kampala",
                isFeatured = false,
                ratingAvg = 4.85,
                reviewCount = 0
            ),
            drawableKey = "fabrics",
            fabricDetail = FabricDetailEntity(
                productId = 0,
                unitType = FabricUnitType.PIECE_6_YARDS.name,
                minOrderUnits = 1,
                swatchAvailable = true,
                swatchPriceUgx = 4000.0,
                printOrigin = "Bamako & Kampala Print",
                widthInches = 44
            )
        )

        addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Emerald Festive Gold Foil Kitenge",
                description = "Deep emerald wax print finished with shimmering gold-leaf diamond borders for Christmas and New Year celebration outfits.",
                section = MarketplaceSection.FABRICS.name,
                category = "Kitenge",
                occasion = "Christmas",
                priceUgx = 22000.0,
                sizes = "Per Yard",
                material = "Gold-Foil Wax Cotton",
                stock = 80,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Kikuubo, Kampala",
                isFeatured = false,
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "fabrics",
            fabricDetail = FabricDetailEntity(
                productId = 0,
                unitType = FabricUnitType.YARD.name,
                minOrderUnits = 3,
                swatchAvailable = true,
                swatchPriceUgx = 4500.0,
                printOrigin = "Kampala Heritage Press",
                widthInches = 45
            )
        )

        // --- CRAFTS (6 products) ---
        val c1 = addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Rwenzori Ceremonial Beaded Collar",
                description = "Hand-strung glass seed bead collar necklace with brass clasp. Over 18 hours of handwork by women artisans in Fort Portal.",
                section = MarketplaceSection.CRAFTS.name,
                category = "Beadwork",
                occasion = "Introductions",
                priceUgx = 125000.0,
                sizes = "Adjustable One-Size",
                material = "Czech Glass Beads & Recycled Brass",
                stock = 14,
                isMadeToOrder = false,
                turnaroundDays = 2,
                location = "Fort Portal & Bugolobi",
                isFeatured = true,
                completeLookGroup = "KAMPALA_ROYAL_LOOK",
                ratingAvg = 4.95,
                reviewCount = 1
            ),
            drawableKey = "crafts"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Hand-Tooled Leather Heritage Clutch",
                description = "Full-grain Ugandan vegetable-tanned leather clutch embossed with African geometric motifs and solid brass turn-lock.",
                section = MarketplaceSection.CRAFTS.name,
                category = "Leather",
                occasion = "Office",
                priceUgx = 145000.0,
                sizes = "28cm x 18cm",
                material = "Full-Grain Leather & Brass",
                stock = 11,
                isMadeToOrder = false,
                turnaroundDays = 2,
                location = "Bugolobi, Kampala",
                isFeatured = true,
                completeLookGroup = "SUNDAY_HERITAGE_LOOK",
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "crafts"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Tooro Woven Raffia Lidded Basket",
                description = "Tightly coiled natural papyrus and raffia grass storage & gift basket dyed with organic hibiscus and bark pigments.",
                section = MarketplaceSection.CRAFTS.name,
                category = "Weaving",
                occasion = "Christmas",
                priceUgx = 78000.0,
                sizes = "32cm Diameter",
                material = "Papyrus Reed & Dyed Raffia",
                stock = 20,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Fort Portal, Uganda",
                isFeatured = false,
                ratingAvg = 4.8,
                reviewCount = 0
            ),
            drawableKey = "crafts"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Hammered Ankole Brass Cuff & Rings",
                description = "Hand-forged recycled brass statement cuff and matching hammered band ring, sealed against tarnish.",
                section = MarketplaceSection.CRAFTS.name,
                category = "Jewellery",
                occasion = "Graduation",
                priceUgx = 68000.0,
                sizes = "Adjustable Cuff",
                material = "Hammered Recycled Brass",
                stock = 25,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Bugolobi, Kampala",
                isFeatured = true,
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "crafts"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Carved Muvule Wood Jewellery Chest",
                description = "Hand-carved Ugandan hardwood keepsake box inlaid with bark cloth lining for watches, beads, and cufflinks.",
                section = MarketplaceSection.CRAFTS.name,
                category = "Wood",
                occasion = "Weddings",
                priceUgx = 110000.0,
                sizes = "22cm x 14cm x 9cm",
                material = "Seasoned Muvule Wood & Bark Cloth",
                stock = 8,
                isMadeToOrder = false,
                turnaroundDays = 2,
                location = "Fort Portal, Uganda",
                isFeatured = false,
                ratingAvg = 4.85,
                reviewCount = 0
            ),
            drawableKey = "crafts"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Kigezi Burnished Terracotta Vessel Set",
                description = "Hand-thrown smoked black-clay pitcher and twin ceremonial cups polished with river stone.",
                section = MarketplaceSection.CRAFTS.name,
                category = "Pottery",
                occasion = "Church",
                priceUgx = 92000.0,
                sizes = "3-Piece Set",
                material = "Smoked Kigezi Clay",
                stock = 9,
                isMadeToOrder = false,
                turnaroundDays = 3,
                location = "Kabale & Kampala",
                isFeatured = false,
                ratingAvg = 4.8,
                reviewCount = 0
            ),
            drawableKey = "crafts"
        )

        // --- HOME & ART (4 Phase 2 products) ---
        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Framed Buganda Geometric Bark-Cloth Wall Art",
                description = "Hand-beaten Masaka Mutuba bark cloth hand-painted in charcoal and gold leaf geometry, mounted in a solid Ugandan mahogany gallery frame.",
                section = MarketplaceSection.HOME_ART.name,
                category = "Wall Art",
                occasion = "Everyday",
                priceUgx = 285000.0,
                sizes = "80cm x 60cm",
                material = "Natural Mutuba Bark Cloth & Mahogany Frame",
                stock = 7,
                isMadeToOrder = true,
                turnaroundDays = 5,
                location = "Bugolobi, Kampala",
                isFeatured = true,
                weightKg = 3.2,
                ratingAvg = 4.95,
                reviewCount = 0
            ),
            drawableKey = "home_art"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Hand-Carved Muvule Hardwood Royal Stool",
                description = "Sculpted from a single block of seasoned Ugandan Muvule timber with satin beeswax finish. Functions as an accent side table or ceremonial stool.",
                section = MarketplaceSection.HOME_ART.name,
                category = "Furniture",
                occasion = "Introductions",
                priceUgx = 420000.0,
                sizes = "42cm H x 34cm W",
                material = "Solid Seasoned Muvule Hardwood",
                stock = 4,
                isMadeToOrder = true,
                turnaroundDays = 8,
                location = "Fort Portal & Kampala",
                isFeatured = true,
                weightKg = 6.5,
                ratingAvg = 5.0,
                reviewCount = 0
            ),
            drawableKey = "home_art"
        )

        addProduct(
            ProductEntity(
                sellerId = craftMakerId,
                title = "Tooro Woven Raffia Pendant Lamp Shade",
                description = "Architectural dome pendant woven by women artisans in Fort Portal, casting warm heritage shadow patterns across dining and living rooms.",
                section = MarketplaceSection.HOME_ART.name,
                category = "Lighting",
                occasion = "Christmas",
                priceUgx = 165000.0,
                sizes = "45cm Diameter (E27 Fitting)",
                material = "Natural Raffia & Papyrus Reed",
                stock = 12,
                isMadeToOrder = false,
                turnaroundDays = 2,
                location = "Fort Portal, Uganda",
                isFeatured = true,
                weightKg = 1.6,
                ratingAvg = 4.9,
                reviewCount = 0
            ),
            drawableKey = "home_art"
        )

        addProduct(
            ProductEntity(
                sellerId = fabricSellerId,
                title = "Kitenge & Brass Luxury Throw Cushion Pair",
                description = "Set of two 50x50cm piped interior cushions pairing Kikuubo gold-medallion wax cotton with solid brass concealed zips.",
                section = MarketplaceSection.HOME_ART.name,
                category = "Interior Textiles",
                occasion = "Weddings",
                priceUgx = 115000.0,
                sizes = "50cm x 50cm (Set of 2)",
                material = "Wax Cotton & Gold Satin Piping",
                stock = 16,
                isMadeToOrder = false,
                turnaroundDays = 1,
                location = "Nakasero, Kampala",
                isFeatured = false,
                weightKg = 1.4,
                ratingAvg = 4.85,
                reviewCount = 0
            ),
            drawableKey = "home_art"
        )

        // 5. Seed 2 Custom Requests with Quotes
        val cr1 = dao.insertCustomRequest(
            CustomRequestEntity(
                buyerId = buyer1Id,
                buyerName = "Amina Kigozi",
                title = "Kwanjula Royal Gomesi & Gold Sash",
                occasion = "Introductions",
                neededByDate = "18 Jan 2027",
                budgetUgx = 480000.0,
                measurements = "Bust 38\", Waist 31\", Hip 42\", Height 5'6\"",
                notes = "Looking for deep black and gold woven silk-cotton blend with structured shoulders and matching headwrap.",
                referencePhotoUri = "",
                status = CustomRequestStatus.QUOTED.name,
                createdAt = now - 2 * dayMs
            )
        )

        dao.insertQuote(
            QuoteEntity(
                requestId = cr1,
                sellerId = designerId,
                sellerName = "Namono Couture Atelier",
                priceUgx = 450000.0,
                depositUgx = 225000.0,
                turnaroundDays = 10,
                notes = "Includes bespoke gold jacquard sash, two fitting check-ins in Kamwokya or via video, and free Kampala boda delivery.",
                status = QuoteStatus.PENDING.name,
                createdAt = now - dayMs
            )
        )

        val cr2 = dao.insertCustomRequest(
            CustomRequestEntity(
                buyerId = buyer2Id,
                buyerName = "David Ssempijja",
                title = "Graduation Tailored Kitenge Dinner Jacket",
                occasion = "Graduation",
                neededByDate = "05 Feb 2027",
                budgetUgx = 340000.0,
                measurements = "Chest 41\", Shoulder 18.5\", Sleeve 25.5\", Waist 34\"",
                notes = "Need UK shipping quote included or courier dispatch after final fit video confirmation.",
                referencePhotoUri = "",
                status = CustomRequestStatus.QUOTED.name,
                createdAt = now - 3 * dayMs
            )
        )

        dao.insertQuote(
            QuoteEntity(
                requestId = cr2,
                sellerId = designerId,
                sellerName = "Namono Couture Atelier",
                priceUgx = 320000.0,
                depositUgx = 160000.0,
                turnaroundDays = 7,
                notes = "Slim-fit single-breasted cut with satin gold lining. Ready for DHL express dispatch to London.",
                status = QuoteStatus.PENDING.name,
                createdAt = now - 2 * dayMs
            )
        )

        // 6. Seed Sample Orders (1 Completed + 1 Delivered ready for Buyer confirmation!)
        val completedOrderId = dao.insertOrder(
            OrderEntity(
                buyerId = buyer1Id,
                status = OrderStatus.COMPLETED.name,
                deliveryOption = DeliveryOption.BODA_KAMPALA.name,
                deliveryAddress = "Plot 14 Kololo Hill Drive, Kampala",
                deliveryFeeUgx = 10000.0,
                subtotalUgx = 215000.0,
                totalUgx = 225000.0,
                depositPaidUgx = 225000.0,
                balanceDueUgx = 0.0,
                isMadeToOrderDeposit = false,
                fitConfirmed = true,
                createdAt = now - 10 * dayMs,
                updatedAt = now - 4 * dayMs
            )
        )
        dao.insertOrderItem(
            OrderItemEntity(
                orderId = completedOrderId,
                productId = p1,
                sellerId = designerId,
                productTitle = "Kampala Gold-Trim Kitenge Blazer",
                quantity = 1,
                unitPriceUgx = 215000.0,
                selectedSize = "M",
                lineTotalUgx = 215000.0
            )
        )
        dao.insertPayment(
            PaymentEntity(
                orderId = completedOrderId,
                buyerId = buyer1Id,
                method = PaymentMethod.MTN_MOMO.name,
                providerMode = "TEST_SIMULATED",
                reference = "MOMO-TEST-88412",
                amountUgx = 225000.0,
                isEscrowHeld = false,
                releasedToSeller = true,
                status = PaymentStatus.RELEASED.name,
                createdAt = now - 10 * dayMs
            )
        )
        dao.insertPayout(
            PayoutEntity(
                sellerId = designerId,
                orderId = completedOrderId,
                grossAmountUgx = 215000.0,
                commissionRate = 0.12,
                commissionAmountUgx = 25800.0,
                netPayableUgx = 189200.0,
                status = PayoutStatus.PAYABLE.name,
                momoNumber = "+256772202101",
                createdAt = now - 4 * dayMs
            )
        )

        val deliveredOrderId = dao.insertOrder(
            OrderEntity(
                buyerId = buyer1Id,
                status = OrderStatus.DELIVERED.name,
                deliveryOption = DeliveryOption.PICKUP_POINT.name,
                deliveryAddress = "Acacia Mall Hub, Kololo, Kampala",
                deliveryFeeUgx = 3000.0,
                subtotalUgx = 125000.0,
                totalUgx = 128000.0,
                depositPaidUgx = 128000.0,
                balanceDueUgx = 0.0,
                isMadeToOrderDeposit = false,
                fitConfirmed = true,
                createdAt = now - 3 * dayMs,
                updatedAt = now - dayMs
            )
        )
        dao.insertOrderItem(
            OrderItemEntity(
                orderId = deliveredOrderId,
                productId = c1,
                sellerId = craftMakerId,
                productTitle = "Rwenzori Ceremonial Beaded Collar",
                quantity = 1,
                unitPriceUgx = 125000.0,
                selectedSize = "Adjustable One-Size",
                lineTotalUgx = 125000.0
            )
        )
        dao.insertPayment(
            PaymentEntity(
                orderId = deliveredOrderId,
                buyerId = buyer1Id,
                method = PaymentMethod.AIRTEL_MONEY.name,
                providerMode = "TEST_SIMULATED",
                reference = "AIRTEL-TEST-55219",
                amountUgx = 128000.0,
                isEscrowHeld = true,
                releasedToSeller = false,
                status = PaymentStatus.HELD_IN_ESCROW.name,
                createdAt = now - 3 * dayMs
            )
        )
        dao.insertPayout(
            PayoutEntity(
                sellerId = craftMakerId,
                orderId = deliveredOrderId,
                grossAmountUgx = 125000.0,
                commissionRate = 0.14,
                commissionAmountUgx = 17500.0,
                netPayableUgx = 107500.0,
                status = PayoutStatus.PENDING_DELIVERY.name,
                momoNumber = "+256782404101",
                createdAt = now - 3 * dayMs
            )
        )

        // 7. Seed Reviews, Saved Items, Addresses, Notifications, Price History, Admin Logs
        dao.insertReview(
            ReviewEntity(
                productId = p1,
                orderId = completedOrderId,
                buyerId = buyer1Id,
                buyerName = "Amina Kigozi",
                rating = 5,
                comment = "Flawless shoulder structure and the gold piping looks couture! Arrived on time by boda in Kampala.",
                isVerifiedPurchase = true,
                createdAt = now - 3 * dayMs
            )
        )
        dao.insertReview(
            ReviewEntity(
                productId = f1,
                orderId = completedOrderId,
                buyerId = buyer2Id,
                buyerName = "David Ssempijja",
                rating = 5,
                comment = "Ordered a swatch first to London, then bought 12 yards. Zero colour bleed after washing.",
                isVerifiedPurchase = true,
                createdAt = now - 5 * dayMs
            )
        )

        dao.insertSavedItem(SavedItemEntity(buyerId = buyer1Id, productId = f1))
        dao.insertSavedItem(SavedItemEntity(buyerId = buyer1Id, productId = c1))

        dao.insertAddress(
            AddressEntity(
                buyerId = buyer1Id,
                label = "Kampala Home",
                fullAddress = "Plot 14 Kololo Hill Drive",
                city = "Kampala",
                country = "Uganda",
                phone = "+256774606101",
                isDefault = true
            )
        )
        dao.insertAddress(
            AddressEntity(
                buyerId = buyer2Id,
                label = "London Diaspora Address",
                fullAddress = "28 Rye Lane, Peckham, SE15 5BS",
                city = "London",
                country = "United Kingdom",
                phone = "+447700900101",
                isDefault = true
            )
        )

        dao.insertPriceHistory(
            PriceHistoryEntity(
                productId = p1,
                productTitle = "Kampala Gold-Trim Kitenge Blazer",
                oldPriceUgx = 240000.0,
                newPriceUgx = 215000.0,
                changedByUserId = adminId,
                changedByName = "Jessica Nakakande",
                reason = "Heritage Launch Promo Pricing",
                changedAt = now - dayMs
            )
        )

        dao.insertNotification(
            NotificationEntity(
                userId = buyer1Id,
                channel = "EMAIL",
                eventType = "NEW_QUOTE",
                title = "New Quote Received",
                body = "Namono Couture Atelier sent a UGX 450,000 quote for Kwanjula Royal Gomesi & Sash.",
                createdAt = now - dayMs
            )
        )
        dao.insertNotification(
            NotificationEntity(
                userId = designerId,
                channel = "SMS",
                eventType = "SELLER_STATUS",
                title = "Seller Verification Approved",
                body = "Welcome to African One 101! Your shop is Verified and featured as Designer of the Month.",
                createdAt = now - 12 * dayMs
            )
        )
        dao.insertNotification(
            NotificationEntity(
                userId = pendingSellerId,
                channel = "EMAIL",
                eventType = "SELLER_STATUS",
                title = "Application Received (Pending Review)",
                body = "Entebbe Stitch Studio is queued for admin verification before listing items.",
                createdAt = now - 2 * dayMs
            )
        )

        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = adminId,
                adminName = "Jessica Nakakande",
                action = "INITIALIZED_MARKETPLACE",
                details = "Seeded verified creators, 18 heritage listings, exchange rates, and promo HERITAGE10.",
                createdAt = now - 14 * dayMs
            )
        )
    }
}
