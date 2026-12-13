package com.example.leafdoctor.data

data class DiseaseInfo(
    val key: String,
    val name: String,
    val plant: String,
    val healthy: Boolean,
    val about: String,
    val symptoms: List<String>,
    val prevention: List<String>
)

object DiseaseRepository {

    private fun norm(s: String) = s.lowercase().trim('_', ' ')

    private val list = listOf(
        DiseaseInfo(
            "tomato___early_blight", "Early Blight", "Tomato", false,
            "A fungal disease (Alternaria solani) that mostly attacks older, lower leaves first.",
            listOf("Brown spots with ring-like (target) patterns", "Yellow area around the spots", "Lower leaves dry up and fall"),
            listOf("Remove and destroy infected leaves", "Rotate crops every 2-3 years", "Water at the base, not on the leaves", "Use a recommended fungicide if it spreads", "Keep plants spaced for good airflow")
        ),
        DiseaseInfo(
            "tomato___late_blight", "Late Blight", "Tomato", false,
            "A fast-spreading disease (Phytophthora infestans) that thrives in cool, wet weather.",
            listOf("Large, dark, water-soaked patches on leaves", "White fuzzy growth under leaves in humid weather", "Brown patches on fruit and stems"),
            listOf("Remove infected plants quickly", "Avoid overhead watering", "Plant resistant varieties", "Do not leave infected plant waste in the field", "Apply a suitable fungicide as advised locally")
        ),
        DiseaseInfo(
            "tomato___leaf_mold", "Leaf Mold", "Tomato", false,
            "A fungal disease that appears in humid, poorly ventilated conditions.",
            listOf("Pale green or yellow spots on top of leaves", "Olive-green or grey mold under the leaves", "Leaves curl and wither"),
            listOf("Improve ventilation and reduce humidity", "Avoid wetting the leaves", "Remove infected leaves", "Use resistant varieties")
        ),
        DiseaseInfo(
            "tomato___septoria_leaf_spot", "Septoria Leaf Spot", "Tomato", false,
            "A fungal disease causing many small spots, usually starting on lower leaves.",
            listOf("Many small round spots with dark edges and grey centres", "Yellowing and dropping of leaves"),
            listOf("Remove infected lower leaves", "Mulch to stop soil splashing on leaves", "Rotate crops", "Water at the base of the plant")
        ),
        DiseaseInfo(
            "tomato___bacterial_spot", "Bacterial Spot", "Tomato", false,
            "A bacterial disease spread by water splash, seeds and tools.",
            listOf("Small dark, greasy-looking spots on leaves", "Spots may have a yellow halo", "Rough scabby spots on fruit"),
            listOf("Use disease-free seed and seedlings", "Avoid working with wet plants", "Clean tools after use", "Rotate crops")
        ),
        DiseaseInfo(
            "tomato___tomato_yellow_leaf_curl_virus", "Yellow Leaf Curl Virus", "Tomato", false,
            "A virus spread by whiteflies. There is no cure once a plant is infected.",
            listOf("Leaves curl upward and turn yellow", "Plant growth is stunted", "Few or no fruits"),
            listOf("Control whiteflies (traps, nets, safe insecticides)", "Remove and destroy infected plants", "Use resistant varieties", "Keep weeds away from the field")
        ),
        DiseaseInfo(
            "tomato___healthy", "Healthy Leaf", "Tomato", true,
            "The leaf looks healthy. No clear signs of disease were detected.",
            listOf("Even green colour", "No spots, curling or mold"),
            listOf("Keep watering regularly at the base", "Check plants weekly", "Keep the field clean of weeds and dead leaves")
        ),
        DiseaseInfo(
            "potato___early_blight", "Early Blight", "Potato", false,
            "A fungal disease that causes target-like spots on older leaves.",
            listOf("Dark brown spots with rings", "Yellowing around spots", "Leaves dry and fall early"),
            listOf("Use certified seed potatoes", "Rotate crops", "Remove infected leaves", "Apply fungicide if needed")
        ),
        DiseaseInfo(
            "potato___late_blight", "Late Blight", "Potato", false,
            "A serious disease that can destroy a crop within days in cool, wet weather.",
            listOf("Dark water-soaked patches on leaves", "White mold under leaves", "Tubers rot"),
            listOf("Plant resistant varieties", "Destroy infected plants", "Avoid overhead irrigation", "Apply fungicide as advised locally")
        ),
        DiseaseInfo(
            "potato___healthy", "Healthy Leaf", "Potato", true,
            "The leaf looks healthy. No clear signs of disease were detected.",
            listOf("Even green colour", "No spots or mold"),
            listOf("Keep monitoring regularly", "Maintain proper watering and spacing")
        ),
        DiseaseInfo(
            "apple___apple_scab", "Apple Scab", "Apple", false,
            "A fungal disease that affects leaves and fruit, common in wet spring weather.",
            listOf("Olive-green to brown velvety spots on leaves", "Scabby spots on fruit"),
            listOf("Rake and remove fallen leaves", "Prune for airflow", "Use resistant varieties", "Apply fungicide at the right time")
        ),
        DiseaseInfo(
            "apple___black_rot", "Black Rot", "Apple", false,
            "A fungal disease that causes leaf spots, fruit rot and cankers on branches.",
            listOf("Purple-edged brown spots on leaves", "Fruit turns brown then black"),
            listOf("Prune out dead or cankered wood", "Remove mummified fruit", "Keep the orchard clean")
        ),
        DiseaseInfo(
            "corn_(maize)___common_rust", "Common Rust", "Corn", false,
            "A fungal disease producing rust-coloured pustules on the leaves.",
            listOf("Small reddish-brown raised pustules on both leaf sides", "Leaves may yellow and dry"),
            listOf("Plant resistant hybrids", "Plant at the recommended time", "Apply fungicide if severe")
        ),
        DiseaseInfo(
            "corn_(maize)___northern_leaf_blight", "Northern Leaf Blight", "Corn", false,
            "A fungal disease causing long lesions on leaves, favoured by moist weather.",
            listOf("Long grey-green or tan cigar-shaped lesions", "Lesions merge and leaves die"),
            listOf("Use resistant hybrids", "Rotate crops", "Bury crop residue after harvest")
        ),
        DiseaseInfo(
            "grape___black_rot", "Black Rot", "Grape", false,
            "A fungal disease affecting leaves and berries in warm, humid conditions.",
            listOf("Small brown circular spots with dark border", "Berries shrivel into hard black mummies"),
            listOf("Remove mummified berries and infected leaves", "Improve airflow by pruning", "Apply fungicide as advised locally")
        ),
        // ---- Demo-mode results (used when no AI model file is installed) ----
        DiseaseInfo(
            "demo_healthy", "Looks Healthy", "Unknown plant", true,
            "The leaf colour looks mostly healthy green. (Demo mode: colour-based estimate only.)",
            listOf("Mostly even green colour", "Few or no brown or yellow areas"),
            listOf("Keep monitoring the plant", "Water at the base", "Scan again if you notice spots")
        ),
        DiseaseInfo(
            "demo_spots", "Possible Leaf Spot / Blight", "Unknown plant", false,
            "Brown or dark patches were found. This can match fungal leaf spot or blight. (Demo mode: colour-based estimate only.)",
            listOf("Brown or dark spots on the leaf", "Possible yellowing near spots"),
            listOf("Remove badly affected leaves", "Avoid wetting leaves when watering", "Improve airflow between plants", "Ask a local agriculture expert to confirm")
        ),
        DiseaseInfo(
            "demo_yellowing", "Possible Yellowing (Nutrient / Virus / Water stress)", "Unknown plant", false,
            "Large yellow areas were found. Causes can be nutrient shortage, over/under watering, or a virus. (Demo mode: colour-based estimate only.)",
            listOf("Yellow patches or yellow leaf edges"),
            listOf("Check watering (not too much or too little)", "Check soil nutrients (nitrogen, iron)", "Check the underside of leaves for insects", "Ask a local agriculture expert to confirm")
        ),
        DiseaseInfo(
            "demo_unclear", "Leaf Not Clear", "Unknown", true,
            "A clear leaf could not be found in the photo.",
            listOf("Not enough leaf area visible"),
            listOf("Take the photo in daylight", "Fill the frame with a single leaf", "Use a plain background")
        )
    )

    private val map = list.associateBy { norm(it.key) }

    fun find(label: String): DiseaseInfo {
        map[norm(label)]?.let { return it }
        val pretty = label.replace("___", " - ").replace("_", " ").trim()
        val isHealthy = label.contains("healthy", ignoreCase = true)
        return DiseaseInfo(
            key = label,
            name = pretty,
            plant = pretty.substringBefore(" - "),
            healthy = isHealthy,
            about = if (isHealthy) "The leaf looks healthy." else "The model detected: $pretty. Detailed information for this disease is not stored in the app yet.",
            symptoms = listOf("Check the leaf for spots, colour change, curling or mold"),
            prevention = listOf(
                "Remove badly infected leaves",
                "Avoid overhead watering",
                "Keep good spacing and airflow",
                "Ask a local agriculture expert or extension office"
            )
        )
    }
}
