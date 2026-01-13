package com.smartservicehub.data.utils

import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.models.Service
import kotlinx.coroutines.tasks.await

object DataSeeder {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun seedServices(): Result<Int> {
        val categories = listOf(
            "Cleaning", "Plumber", "Electrician", "Appliance Repair",
            "AC Repair", "Mechanic", "Tutor", "Carpenter",
            "Painter", "Pest Control", "Security"
        )

        val serviceNames = mapOf(
            "Cleaning" to listOf("Full Home Deep Cleaning", "Bathroom Cleaning", "Kitchen Deep Cleaning", "Sofa Cleaning", "Carpet Cleaning", "Window Cleaning", "Balcony Cleaning", "Disinfection Service", "Water Tank Cleaning", "Office Cleaning", "Move-in Cleaning", "Post-Construction Cleaning", "Septic Tank Cleaning", "Mattress Cleaning", "Curtain Cleaning", "Fridge Cleaning", "Oven Cleaning", "Chimney Cleaning", "Pet Hair Removal", "Dusting Service"),
            "Plumber" to listOf("Tap Repair", "Leakage Detection", "Pipe Fitting", "Basin Installation", "Toilet Repair", "Flush Service", "Tank Cleaning", "Drainage Unclogging", "Geyser Installation", "Shower Repair", "Kitchen Sink Fix", "Water Meter Fitting", "Garden Pipe Layout", "Emergency Leakage", "New Construction Plumbing", "Commercial Plumbing", "Solar Heater Installation", "Gas Pipe Fitting", "Wall Mixer Repair", "Full Bathroom Plumbing"),
            "Electrician" to listOf("Fan Installation", "Switchboard Repair", "Light Fitting", "MCB Replacement", "House Wiring", "Inverter Setup", "AC Wiring", "Doorbell Installation", "Geyser Connection", "Smart Home Lighting", "Circuit Repair", "Meter Box Shifting", "Socket Fix", "Garden Lighting", "Commercial Wiring", "Safety Audit", "Generator Maintenance", "TV Mounting Wiring", "Earthing Service", "Decorative Lighting"),
            "Appliance Repair" to listOf("Washing Machine Repair", "Refrigerator Service", "Microwave Repair", "Dishwasher Fix", "Television Repair", "Kitchen Chimney Service", "Air Cooler Repair", "Vacuum Cleaner Fix", "Mixer Grinder Repair", "Water Purifier (RO) Service", "Laptop Repair", "Printer Service", "Iron Repair", "Juicer Mixer Fix", "Food Processor Repair", "Treadmill Service", "Induction Cooktop Repair", "Speaker Repair", "Projector Service", "Smart Watch Fix"),
            "AC Repair" to listOf("AC Servicing", "Gas Refilling", "AC Installation", "AC Uninstallation", "PCB Repair", "Leakage Repair", "Dry Service", "Wet Service", "Window AC Repair", "Split AC Fix", "Cassette AC Service", "Ductable AC Maintenance", "Compressor Replacement", "Capacitor Change", "Fan Motor Repair", "Remote Replacement", "Coil Cleaning", "Filter Replacement", "Drainage Fixing", "Smart AC Retrofit"),
            "Mechanic" to listOf("Car General Service", "Car Deep Wash", "Engine Oil Change", "Brake Repair", "Clutch Overhaul", "Suspension Fix", "Battery Jumpstart", "Flat Tyre Fix", "Car AC Service", "Denting & Painting", "Car Detailing", "Roadside Assistance", "Bike General Service", "Bike Chain Lubrication", "Tyre Replacement", "Wheel Alignment", "Wheel Balancing", "Car Scan & Diagnosis", "Electrical Fault Fix", "Car Interior Cleaning"),
            "Tutor" to listOf("Project Math Tutor", "English Language Coach", "Science Home Tuition", "History Academic Help", "Coding for Kids", "Music (Guitar) Classes", "Piano Lessons", "Art & Craft Class", "Dance Instructor", "Yoga Private sessions", "Personal Fitness Trainer", "French Language Tutor", "Spanish Language Coach", "Cooking & Baking Class", "Chess Coaching", "Public Speaking Coach", "Exam Prep (SAT/GRE)", "Digital Marketing Tutor", "Graphic Design Coach", "Vedic Maths Tutor"),
            "Carpenter" to listOf("Furniture Assembly", "Door Lock Installation", "Wardrobe Repair", "Kitchen Cabinet Fix", "Bed Frame Assembly", "Window Hinge Repair", "Custom Shevling", "Wood Polishing", "Office Chair Repair", "Sofa Frame Fix", "Drawer Slide Replacement", "Dining Table Polishing", "Wall Shelf Mounting", "Wooden Floor Installation", "Main Door Repair", "Child Proofing Furniture", "Lockout Emergency", "Handle & Knob Fitting", "Curtain Rod Installation", "Wall Clock Mounting"),
            "Painter" to listOf("Full Home Interior Painting", "Exterior Wall Painting", "Accent Wall Texture", "Waterproofing Service", "Stipple Finish", "Metallic Paint Design", "Wood Polishing", "Metal Painting (Grills)", "Room Refresh (Single Room)", "Office Painting", "Wallpaper Installation", "Stencil Art", "Damp Proofing", "Enamel Paint Finish", "Graffiti Art", "Seepage Treatment", "Ceiling Painting", "Door & Window Painting", "Cabinet Refinishing", "Industrial Painting"),
            "Pest Control" to listOf("Cockroach Control", "Termite Treatment", "Bed Bug Removal", "Ant Treatment", "Mosquito Control", "Rodent Control", "General Pest Control", "Wood Borer Treatment", "Silverfish Control", "Flea & Tick Treatment", "Honey Bee Removal", "Spider Control", "Lizard Control", "Pigeon Netting", "Drain Cleaning (Pest)", "Store Room Treatment", "Office Pest Control", "Garden Pest Management", "Deep Cleaning integration", "Herbal Pest Control"),
            "Security" to listOf("CCTV Installation", "Smart Lock Setup", "Bio-metric Attendance", "Video Door Phone", "Burglar Alarm System", "Fire Alarm Installation", "Guard Service (Per Shift)", "Bodyguard Service", "Event Security", "Security Audit", "Gate Automation", "Solar Fencing", "Safe Installation", "Network Security Setup", "Access Control System", "GPS Tracking (Vehicle)", "Emergency SOS Setup", "Night Vision Camera", "IP Camera Networking", "Security Consultation")
        )

        val imageMap = mapOf(
            "Cleaning" to "https://images.unsplash.com/photo-1581578731548-c64695ce6958?w=500&q=80",
            "Plumber" to "https://images.unsplash.com/photo-1542013936693-8846383242ef?w=500&q=80",
            "Electrician" to "https://images.unsplash.com/photo-1621905252507-b354bcadcabc?w=500&q=80",
            "Appliance Repair" to "https://images.unsplash.com/photo-1581092160562-40aa08e78837?w=500&q=80",
            "AC Repair" to "https://images.unsplash.com/photo-1581092918056-0c4c3acd3789?w=500&q=80",
            "Mechanic" to "https://images.unsplash.com/photo-1486262715619-67b85e0b08d3?w=500&q=80",
            "Tutor" to "https://images.unsplash.com/photo-1524178232363-1fb28f74b0cd?w=500&q=80",
            "Carpenter" to "https://images.unsplash.com/photo-1533090161767-e6ffed986c88?w=500&q=80",
            "Painter" to "https://images.unsplash.com/photo-1589939705384-5185137a7f0f?w=500&q=80",
            "Pest Control" to "https://images.unsplash.com/photo-1563453392212-326f5e854473?w=500&q=80",
            "Security" to "https://images.unsplash.com/photo-1557597774-9d273605dfa9?w=500&q=80"
        )

        var addedCount = 0
        try {
            for (category in categories) {
                val names = serviceNames[category] ?: continue
                for (i in names.indices) {
                    val name = names[i]
                    val id = "${category.lowercase().replace(" ", "_")}_$i"
                    val service = Service(
                        id = id,
                        name = name,
                        category = category,
                        description = "Professional $name services for your home and office.",
                        basePrice = (299 + (i * 50)).toDouble(),
                        discountPrice = (249 + (i * 45)).toDouble(),
                        rating = 4.0 + (java.util.Random().nextFloat() * 1.0),
                        reviewCount = 10 + (java.util.Random().nextInt(100)),
                        active = true,
                        imageUrl = imageMap[category] ?: "",
                        timeRequired = "${1 + (i % 3)} - ${2 + (i % 3)} Hours",
                        warranty = "30 Days Service Guarantee",
                        equipment = listOf("All professional tools & equipment provided"),
                        highlights = listOf("Expert Professionals", "Safe & Secure", "Guaranteed Quality"),
                        professionals = listOf("${1 + (i % 2)} Professional(s)"),
                        inclusions = listOf("Service Check", "Cleaning", "Maintenance")
                    )
                    
                    firestore.collection("services").document(id).set(service).await()
                    addedCount++
                }
            }
            return Result.success(addedCount)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
}
