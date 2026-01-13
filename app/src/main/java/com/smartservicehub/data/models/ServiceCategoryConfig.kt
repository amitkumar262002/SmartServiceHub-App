package com.smartservicehub.data.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

// Data class to define the configuration for each of the 12 distinct pages
data class ServiceCategoryConfig(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val colorHex: Long,
    val description: String,
    val specializedFeatures: List<SpecializedFeature>,
    val quickFilters: List<String>,
    val subServices: List<SubService>
)

data class SpecializedFeature(
    val title: String,
    val icon: ImageVector,
    val actionId: String
)

data class SubService(
    val name: String,
    val priceRange: String,
    val duration: String
)

object CategoryConfigs {
    val allConfigs = listOf(
        ServiceCategoryConfig(
            id = "cleaning",
            title = "Cleaning",
            icon = Icons.Default.CleaningServices,
            colorHex = 0xFFFFD700,
            description = "Premium home and office cleaning solutions.",
            specializedFeatures = listOf(
                SpecializedFeature("Deep Clean Checklist", Icons.Default.Checklist, "checklist"),
                SpecializedFeature("Sanitization Mode", Icons.Default.Sanitizer, "sanitize"),
                SpecializedFeature("Maid Selection", Icons.Default.Face, "maid_select")
            ),
            quickFilters = listOf("Full Home", "Kitchen", "Bathroom", "Sofa"),
            subServices = listOf(
                SubService("Full Home Deep Clean", "₹2499-4999", "4-6 Hrs"),
                SubService("Kitchen Degreasing", "₹999-1499", "2-3 Hrs"),
                SubService("Sofa Shampooing", "₹499/seat", "1-2 Hrs")
            )
        ),
        ServiceCategoryConfig(
            id = "electrician",
            title = "Electrician",
            icon = Icons.Default.Bolt,
            colorHex = 0xFFFFD700,
            description = "Expert electrical repairs and installations.",
            specializedFeatures = listOf(
                SpecializedFeature("Urgency Status", Icons.Default.Warning, "urgency"),
                SpecializedFeature("Appliance Check", Icons.Default.Cable, "appliance"),
                SpecializedFeature("Load Calculation", Icons.Default.Calculate, "load_calc")
            ),
            quickFilters = listOf("Repair", "Installation", "Wiring", "Safety Check"),
            subServices = listOf(
                SubService("Fan/Light Repair", "₹299", "30 Mins"),
                SubService("MCB Replacement", "₹499", "45 Mins"),
                SubService("Full Wiring Check", "₹1499", "2-3 Hrs")
            )
        ),
        ServiceCategoryConfig(
            id = "plumber",
            title = "Plumber",
            icon = Icons.Default.Plumbing,
            colorHex = 0xFFFFD700,
            description = "Leak fixes, fitting installations, and pipe work.",
            specializedFeatures = listOf(
                SpecializedFeature("Leak Detector", Icons.Default.WaterDrop, "leak"),
                SpecializedFeature("Video Diagnosis", Icons.Default.Videocam, "video_diag"),
                SpecializedFeature("Emergency SOS", Icons.Default.Sos, "sos")
            ),
            quickFilters = listOf("Leakage", "Installation", "Blockage", "Tank"),
            subServices = listOf(
                SubService("Tap Washer Change", "₹199", "30 Mins"),
                SubService("Pipe Blockage Removal", "₹799", "1 Hr"),
                SubService("Tank Cleaning", "₹999", "2 Hrs")
            )
        ),
        ServiceCategoryConfig(
            id = "appliance",
            title = "Appliance Repair",
            icon = Icons.Default.Build,
            colorHex = 0xFFFFD700,
            description = "Repairing Washing Machines, Fridges, and more.",
            specializedFeatures = listOf(
                SpecializedFeature("Model Lookup", Icons.Default.Search, "model"),
                SpecializedFeature("Part Warranty", Icons.Default.VerifiedUser, "warranty"),
                SpecializedFeature("Annual Maintenance", Icons.Default.CalendarToday, "amc")
            ),
            quickFilters = listOf("Washing Machine", "Fridge", "Microwave", "TV"),
            subServices = listOf(
                SubService("Washing Machine Check", "₹499", "1 Hr"),
                SubService("Fridge Gas Refill", "₹1999", "2 Hrs"),
                SubService("TV PCB Repair", "₹2499", "3 Days")
            )
        ),
        ServiceCategoryConfig(
            id = "ac_repair",
            title = "AC Repair",
            icon = Icons.Default.AcUnit,
            colorHex = 0xFFFFD700,
            description = "Cooling solutions, servicing, and gas refilling.",
            specializedFeatures = listOf(
                SpecializedFeature("Gas Leak Check", Icons.Default.CloudQueue, "gas_check"),
                SpecializedFeature("Jet Service", Icons.Default.Water, "jet_service"),
                SpecializedFeature("Smart AC Setup", Icons.Default.SettingsRemote, "smart_ac")
            ),
            quickFilters = listOf("Service", "Repair", "Installation", "Gas"),
            subServices = listOf(
                SubService("Standard Service", "₹599", "1 Hr"),
                SubService("Foam Jet Service", "₹999", "1.5 Hrs"),
                SubService("Gas Refill (R32)", "₹2499", "1 Hr")
            )
        ),
        ServiceCategoryConfig(
            id = "mechanic",
            title = "Mechanic",
            icon = Icons.Default.DirectionsCar,
            colorHex = 0xFFFFD700,
            description = "Car and bike breakdown assistance and service.",
            specializedFeatures = listOf(
                SpecializedFeature("Towing Request", Icons.Default.LocalShipping, "towing"),
                SpecializedFeature("Battery Jumpstart", Icons.Default.BatteryChargingFull, "jumpstart"),
                SpecializedFeature("Live Track Mechanic", Icons.Default.GpsFixed, "track_mech")
            ),
            quickFilters = listOf("Car", "Bike", "Breakdown", "Service"),
            subServices = listOf(
                SubService("Car General Service", "₹2999", "4 Hrs"),
                SubService("Bike Oil Change", "₹499", "1 Hr"),
                SubService("Flat Tyre Fix", "₹299", "30 Mins")
            )
        ),
        ServiceCategoryConfig(
            id = "tutor",
            title = "Tutor",
            icon = Icons.Default.School,
            colorHex = 0xFFFFD700,
            description = "Academic and skill-based home tuition.",
            specializedFeatures = listOf(
                SpecializedFeature("Book Demo Class", Icons.Default.PlayCircle, "demo"),
                SpecializedFeature("Subject Planner", Icons.Default.MenuBook, "planner"),
                SpecializedFeature("Tutor Resume", Icons.Default.Description, "resume")
            ),
            quickFilters = listOf("Maths", "Science", "English", "Computers"),
            subServices = listOf(
                SubService("Home Tuition (Monthly)", "₹4000+", "1 Hr/Day"),
                SubService("Exams Crash Course", "₹9999", "1 Month"),
                SubService("Coding for Kids", "₹599/class", "1 Hr")
            )
        ),
        ServiceCategoryConfig(
            id = "carpenter",
            title = "Carpenter",
            icon = Icons.Default.Carpenter,
            colorHex = 0xFFFFD700,
            description = "Furniture repair, assembly, and custom woodwork.",
            specializedFeatures = listOf(
                SpecializedFeature("Design Catalog", Icons.Default.PhotoLibrary, "catalog"),
                SpecializedFeature("Wood Selector", Icons.Default.Forest, "wood_select"),
                SpecializedFeature("Measurements", Icons.Default.Straighten, "measure")
            ),
            quickFilters = listOf("Repair", "Assembly", "New Furniture", "Door/Lock"),
            subServices = listOf(
                SubService("Furniture Assembly", "₹499", "1 Hr"),
                SubService("Door Lock Change", "₹399", "30 Mins"),
                SubService("Custom Wadrobe", "Quote", "Project")
            )
        ),
        ServiceCategoryConfig(
            id = "painter",
            title = "Painter",
            icon = Icons.Default.FormatPaint,
            colorHex = 0xFFFFD700,
            description = "Wall painting, waterproofing, and wallpapers.",
            specializedFeatures = listOf(
                SpecializedFeature("Color Visualizer", Icons.Default.ColorLens, "visualizer"),
                SpecializedFeature("Area Calculator", Icons.Default.SquareFoot, "area_calc"),
                SpecializedFeature("Express Painting", Icons.Default.Speed, "express")
            ),
            quickFilters = listOf("Interior", "Exterior", "Waterproof", "Texture"),
            subServices = listOf(
                SubService("Wall Painting (Plastic)", "₹12/sqft", "Project"),
                SubService("Accent Wall Texture", "₹25/sqft", "Project"),
                SubService("Waterproofing", "₹35/sqft", "Project")
            )
        ),
        ServiceCategoryConfig(
            id = "pest_control",
            title = "Pest Control",
            icon = Icons.Default.BugReport,
            colorHex = 0xFFFFD700,
            description = "Termite, cockroach, and mosquito cleaning.",
            specializedFeatures = listOf(
                SpecializedFeature("Infestation Scan", Icons.Default.Radar, "scan"),
                SpecializedFeature("Chemical Safety", Icons.Default.Science, "chemical"),
                SpecializedFeature("Annual Plan", Icons.Default.DateRange, "amc")
            ),
            quickFilters = listOf("Cockroach", "Termite", "Bed Bugs", "Mosquito"),
            subServices = listOf(
                SubService("General Pest Control", "₹899", "1 Hr"),
                SubService("Termite Treatment", "₹5/sqft", "Project"),
                SubService("Bed Bug Spray", "₹1499", "2 Hrs")
            )
        ),
        ServiceCategoryConfig(
            id = "security",
            title = "Security",
            icon = Icons.Default.Security,
            colorHex = 0xFFFFD700,
            description = "Guards, CCTV installation, and smart locks.",
            specializedFeatures = listOf(
                SpecializedFeature("CCTV Preview", Icons.Default.Videocam, "cctv"),
                SpecializedFeature("Guard Profile", Icons.Default.Badge, "guard"),
                SpecializedFeature("Risk Assessment", Icons.Default.Analytics, "risk")
            ),
            quickFilters = listOf("Guard", "CCTV", "Smart Lock", "Event"),
            subServices = listOf(
                SubService("Security Guard (Shift)", "₹800/shift", "8 Hrs"),
                SubService("CCTV Installation", "₹499/cam", "2 Hrs"),
                SubService("Smart Lock Setup", "₹1499", "1.5 Hrs")
            )
        ),
        ServiceCategoryConfig(
            id = "movers",
            title = "Movers & Packers",
            icon = Icons.Default.LocalShipping,
            colorHex = 0xFFFFD700,
            description = "Shift your home or office with ease.",
            specializedFeatures = listOf(
                SpecializedFeature("Inventory List", Icons.Default.ListAlt, "inventory"),
                SpecializedFeature("Truck Selector", Icons.Default.LocalShipping, "truck"),
                SpecializedFeature("Insurance", Icons.Default.Verified, "insurance")
            ),
            quickFilters = listOf("Within City", "Intercity", "Vehicle", "Storage"),
            subServices = listOf(
                SubService("1BHK Shift", "₹6999", "1 Day"),
                SubService("Bike Transport", "₹3999", "3 Days"),
                SubService("Warehousing", "₹200/day", "Daily")
            )
        )
    )

    fun getConfig(id: String): ServiceCategoryConfig {
        return allConfigs.find { it.id == id } ?: allConfigs.first()
    }
}
