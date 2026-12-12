package com.poc.appcomponents.searchablelist.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

enum class BillerCategory(val displayName: String, val icon: ImageVector) {
    ELECTRICITY("Electricity & Power", Icons.Default.Warning),
    WATER("Water & Utilities", Icons.Default.Build),
    GAS("Gas & Heating", Icons.Default.Warning),
    TELECOM("Mobile & Internet", Icons.Default.Phone),
    FINANCIAL("Financial & Banking", Icons.Default.Star),
    INSURANCE("Insurance Services", Icons.Default.Lock),
    ENTERTAINMENT("Streaming & Media", Icons.Default.PlayArrow),
    GOVERNMENT("Taxes & Government", Icons.Default.Info),
    HOUSING("Housing & Rent", Icons.Default.Home),
    OTHER("Services & Retail", Icons.Default.ShoppingCart)
}

data class Biller(
    val id: String,
    val name: String,
    val category: BillerCategory,
    val description: String,
    val accountFormatHint: String
)

object SampleBillerData {
    val allBillers: List<Biller> = listOf(
        // Electricity (1-10)
        Biller("biller-001", "NextEra Energy Services", BillerCategory.ELECTRICITY, "Clean renewable energy for residential and commercial", "10-Digit Account Number"),
        Biller("biller-002", "Consolidated Edison (ConEd)", BillerCategory.ELECTRICITY, "New York metropolitan electric power service", "15-Digit Customer ID"),
        Biller("biller-003", "Pacific Gas & Electric (PG&E)", BillerCategory.ELECTRICITY, "Northern & Central California power distributor", "10-Digit Account Code"),
        Biller("biller-004", "Duke Energy Carolinas", BillerCategory.ELECTRICITY, "Southeast region power and light distribution", "12-Digit Account Number"),
        Biller("biller-005", "Southern Company Power", BillerCategory.ELECTRICITY, "Georgia & Alabama electrical power network", "10-Digit Account Code"),
        Biller("biller-006", "Florida Power & Light (FPL)", BillerCategory.ELECTRICITY, "Statewide Florida residential electricity billing", "10-Digit FPL Account"),
        Biller("biller-007", "Texas Electric Grid Co-op", BillerCategory.ELECTRICITY, "Texas regional electric distribution service", "9-Digit ESI ID"),
        Biller("biller-008", "Commonwealth Edison (ComEd)", BillerCategory.ELECTRICITY, "Chicago & Northern Illinois power supplier", "10-Digit ComEd Account"),
        Biller("biller-009", "Xcel Energy Power", BillerCategory.ELECTRICITY, "Midwest & Mountain West electric provider", "10-Digit Account ID"),
        Biller("biller-010", "DTE Energy Electric", BillerCategory.ELECTRICITY, "Detroit metro area electric utility provider", "12-Digit Customer Code"),

        // Water & Utilities (11-20)
        Biller("biller-011", "American Water Works", BillerCategory.WATER, "Nationwide clean drinking water distribution", "10-Digit Water Account"),
        Biller("biller-012", "California Water Service", BillerCategory.WATER, "Cal Water municipal drinking supply network", "10-Digit Account Number"),
        Biller("biller-013", "Essential Utilities Water", BillerCategory.WATER, "Aqua America regional water & wastewater", "11-Digit Customer ID"),
        Biller("biller-014", "New York City Water Board", BillerCategory.WATER, "NYC DEP municipal water supply billing", "13-Digit Property BBL"),
        Biller("biller-015", "Middlesex Water Company", BillerCategory.WATER, "New Jersey municipal & commercial water supply", "9-Digit Account Code"),
        Biller("biller-016", "York Water Utilities", BillerCategory.WATER, "Pennsylvania clean water supply service", "10-Digit Customer Account"),
        Biller("biller-017", "SJW Water Group", BillerCategory.WATER, "San Jose & West Coast municipal water supply", "10-Digit Meter Account"),
        Biller("biller-018", "Artesian Water Resources", BillerCategory.WATER, "Delaware Peninsula public water distribution", "8-Digit Account ID"),
        Biller("biller-019", "Connecticut Water Service", BillerCategory.WATER, "New England regional public water distributor", "10-Digit Customer Number"),
        Biller("biller-020", "Aqua America Utilities", BillerCategory.WATER, "Mid-Atlantic residential drinking water system", "11-Digit Account ID"),

        // Gas & Heating (21-30)
        Biller("biller-021", "Atmos Energy Natural Gas", BillerCategory.GAS, "Natural gas distribution across Southern states", "12-Digit Account Code"),
        Biller("biller-022", "CenterPoint Energy Gas", BillerCategory.GAS, "Texas & Midwest natural gas distribution", "10-Digit Account Number"),
        Biller("biller-023", "National Grid Gas Network", BillerCategory.GAS, "Northeast natural gas Heating & power supply", "10-Digit Customer ID"),
        Biller("biller-024", "Dominion Energy Natural Gas", BillerCategory.GAS, "Virginia & Ohio natural gas distribution", "12-Digit Gas Account"),
        Biller("biller-025", "Texas Gas Service", BillerCategory.GAS, "Municipal natural gas & heating provider", "10-Digit Customer Number"),
        Biller("biller-026", "Spire Energy Gas", BillerCategory.GAS, "Missouri & Alabama clean natural gas supply", "12-Digit Account Code"),
        Biller("biller-027", "Southwest Gas Corporation", BillerCategory.GAS, "Arizona, Nevada & California natural gas", "10-Digit Customer ID"),
        Biller("biller-028", "Northwest Natural Gas (NW Natural)", BillerCategory.GAS, "Oregon & Washington natural gas provider", "10-Digit Account Code"),
        Biller("biller-029", "Chesapeake Utilities Gas", BillerCategory.GAS, "Delmarva peninsula natural gas distribution", "9-Digit Customer ID"),
        Biller("biller-030", "NiSource Gas Distribution", BillerCategory.GAS, "Columbia Gas regional natural gas network", "12-Digit Account Code"),

        // Mobile & Telecom (31-40)
        Biller("biller-031", "AT&T Mobility Wireless", BillerCategory.TELECOM, "Nationwide 5G mobile & fiber broadband", "10-Digit Wireless Phone"),
        Biller("biller-032", "Verizon Wireless Services", BillerCategory.TELECOM, "Cellular voice, 5G data & Home Internet", "10-Digit Account Number"),
        Biller("biller-033", "T-Mobile USA", BillerCategory.TELECOM, "5G mobile voice & Home Internet plans", "9-Digit Account ID"),
        Biller("biller-034", "Comcast Xfinity Internet", BillerCategory.TELECOM, "Cable TV, Gigabit fiber & home Wi-Fi", "16-Digit Xfinity Account"),
        Biller("biller-035", "Charter Spectrum Cable", BillerCategory.TELECOM, "High-speed broadband internet & TV packages", "16-Digit Account Number"),
        Biller("biller-036", "Google Fiber Broadband", BillerCategory.TELECOM, "Ultra-fast gigabit fiber internet service", "10-Digit Fiber Account"),
        Biller("biller-037", "Starlink Satellite Internet", BillerCategory.TELECOM, "Global low-Earth orbit satellite broadband", "12-Digit Account Code"),
        Biller("biller-038", "Cox Communications Broadband", BillerCategory.TELECOM, "Residential cable internet & digital phone", "11-Digit Account ID"),
        Biller("biller-039", "Frontier Communications Fiber", BillerCategory.TELECOM, "Fiber-optic internet & home phone billing", "17-Digit Customer ID"),
        Biller("biller-040", "CenturyLink Lumen Fiber", BillerCategory.TELECOM, "Residential DSL & high-speed fiber internet", "9-Digit Billing Account"),

        // Financial & Banking (41-50)
        Biller("biller-041", "Chase Auto Loan Financial", BillerCategory.FINANCIAL, "Automobile financing & vehicle lease billing", "10-Digit Loan Number"),
        Biller("biller-042", "Bank of America Credit Card", BillerCategory.FINANCIAL, "Visa & Mastercard consumer credit cards", "16-Digit Credit Card"),
        Biller("biller-043", "Wells Fargo Home Mortgage", BillerCategory.FINANCIAL, "Residential real estate mortgage lending", "10-Digit Loan ID"),
        Biller("biller-044", "Capital One Financial Card", BillerCategory.FINANCIAL, "Venture & Quicksilver consumer credit cards", "16-Digit Card Number"),
        Biller("biller-045", "Citibank Consumer Lending", BillerCategory.FINANCIAL, "Personal loans & Citi credit card accounts", "16-Digit Account Number"),
        Biller("biller-046", "Discover Financial Card Services", BillerCategory.FINANCIAL, "Discover Cashback credit & personal loans", "16-Digit Card Number"),
        Biller("biller-047", "American Express Global", BillerCategory.FINANCIAL, "Amex Charge Card & Platinum credit services", "15-Digit Card Number"),
        Biller("biller-048", "Fidelity Investments Credit", BillerCategory.FINANCIAL, "Rewards credit card & brokerage accounts", "16-Digit Card ID"),
        Biller("biller-049", "USAA Bank Financial", BillerCategory.FINANCIAL, "Military member auto loans & credit cards", "10-Digit USAA Number"),
        Biller("biller-050", "Navy Federal Credit Union", BillerCategory.FINANCIAL, "Member auto loans, mortgages & credit", "10-Digit Member ID"),

        // Insurance (51-60)
        Biller("biller-051", "State Farm Mutual Insurance", BillerCategory.INSURANCE, "Auto, home, health & life insurance policies", "10-Digit Policy Number"),
        Biller("biller-052", "Geico General Insurance", BillerCategory.INSURANCE, "Automobile & motorcycle insurance coverage", "10-Digit Policy ID"),
        Biller("biller-053", "Progressive Casualty Insurance", BillerCategory.INSURANCE, "Commercial & personal auto insurance plans", "9-Digit Policy Code"),
        Biller("biller-054", "Allstate Property & Casualty", BillerCategory.INSURANCE, "Homeowners, renter & auto protection", "10-Digit Policy Number"),
        Biller("biller-055", "Prudential Life Insurance", BillerCategory.INSURANCE, "Individual life & annuity policy billing", "9-Digit Policy ID"),
        Biller("biller-056", "Liberty Mutual Insurance", BillerCategory.INSURANCE, "Property, casualty & umbrella liability", "10-Digit Policy Code"),
        Biller("biller-057", "Nationwide Insurance Mutual", BillerCategory.INSURANCE, "Pet, auto, home & business insurance", "9-Digit Policy ID"),
        Biller("biller-058", "Travelers Indemnity Insurance", BillerCategory.INSURANCE, "Commercial property & personal liability", "10-Digit Account Number"),
        Biller("biller-059", "Hartford Financial Insurance", BillerCategory.INSURANCE, "AARP auto & business insurance plans", "10-Digit Policy Number"),
        Biller("biller-060", "MetLife Benefits Insurance", BillerCategory.INSURANCE, "Dental, vision & supplemental life plans", "9-Digit Customer ID"),

        // Entertainment & Streaming (61-70)
        Biller("biller-061", "Netflix Streaming Media", BillerCategory.ENTERTAINMENT, "Monthly video streaming subscription", "Registered Email Address"),
        Biller("biller-062", "Spotify Music Premium", BillerCategory.ENTERTAINMENT, "Digital music & podcast streaming service", "Registered Account Email"),
        Biller("biller-063", "Hulu Subscription Video", BillerCategory.ENTERTAINMENT, "On-demand movies & Live TV streaming", "Account Email Address"),
        Biller("biller-064", "Disney+ Streaming Service", BillerCategory.ENTERTAINMENT, "Disney, Pixar, Marvel & Star Wars movies", "Account Login Email"),
        Biller("biller-065", "HBO Max Entertainment", BillerCategory.ENTERTAINMENT, "Warner Bros movies & original series", "Account Email ID"),
        Biller("biller-066", "Apple One Subscription", BillerCategory.ENTERTAINMENT, "Apple Music, TV+, Arcade & iCloud storage", "Apple ID Email"),
        Biller("biller-067", "Amazon Prime Membership", BillerCategory.ENTERTAINMENT, "Prime Video streaming & shopping delivery", "Amazon Login Email"),
        Biller("biller-068", "YouTube Premium Media", BillerCategory.ENTERTAINMENT, "Ad-free video streaming & YouTube Music", "Google Account Email"),
        Biller("biller-069", "Paramount+ Streaming", BillerCategory.ENTERTAINMENT, "CBS sports, live news & movies streaming", "Paramount Account Email"),
        Biller("biller-070", "Peacock TV Subscription", BillerCategory.ENTERTAINMENT, "NBCUniversal movies, shows & live sports", "Peacock Account Email"),

        // Government & Taxes (71-80)
        Biller("biller-071", "IRS Federal Income Tax", BillerCategory.GOVERNMENT, "United States Department of the Treasury", "9-Digit SSN or EIN"),
        Biller("biller-072", "California Franchise Tax Board", BillerCategory.GOVERNMENT, "State income tax & corporate filing fees", "9-Digit SSN or Tax ID"),
        Biller("biller-073", "New York Dept of Taxation", BillerCategory.GOVERNMENT, "NYS personal & sales tax payments", "9-Digit Taxpayer ID"),
        Biller("biller-074", "Texas Comptroller Taxes", BillerCategory.GOVERNMENT, "Sales tax, franchise tax & motor fuel", "11-Digit Taxpayer Number"),
        Biller("biller-075", "Florida Dept of Revenue", BillerCategory.GOVERNMENT, "State reemployment & sales tax billing", "10-Digit Account Number"),
        Biller("biller-076", "US Toll Pass E-ZPass", BillerCategory.GOVERNMENT, "Highway toll road electronic transponder", "11-Digit Transponder ID"),
        Biller("biller-077", "FasTrak Toll Authority", BillerCategory.GOVERNMENT, "Bay Area & California bridge toll billing", "10-Digit Account Number"),
        Biller("biller-078", "SunPass Florida Tolls", BillerCategory.GOVERNMENT, "Florida turnpike & express toll account", "12-Digit SunPass ID"),
        Biller("biller-079", "TxTag Texas Toll Roads", BillerCategory.GOVERNMENT, "Austin & Statewide Texas toll road billing", "10-Digit Account ID"),
        Biller("biller-080", "Municipal Property Tax Dept", BillerCategory.GOVERNMENT, "City real estate property tax assessment", "12-Digit Parcel Number"),

        // Housing & Rent (81-90)
        Biller("biller-081", "Greystar Property Management", BillerCategory.HOUSING, "Residential apartment rent & amenity fees", "10-Digit Resident ID"),
        Biller("biller-082", "Equity Residential Rent", BillerCategory.HOUSING, "Luxury apartment community rent portal", "9-Digit Tenant Account"),
        Biller("biller-083", "AvalonBay Communities Rent", BillerCategory.HOUSING, "Multi-family home rental payments", "10-Digit Resident Code"),
        Biller("biller-084", "Lincoln Property Management", BillerCategory.HOUSING, "Commercial & residential leasing portal", "10-Digit Tenant ID"),
        Biller("biller-085", "Camden Property Trust", BillerCategory.HOUSING, "Apartment rent, parking & storage billing", "8-Digit Tenant Account"),
        Biller("biller-086", "FirstService Residential HOA", BillerCategory.HOUSING, "Homeowners association dues & assessment", "10-Digit HOA Account"),
        Biller("biller-087", "Associa HOA Management", BillerCategory.HOUSING, "Condo & neighborhood HOA fee collector", "11-Digit Account Code"),
        Biller("biller-088", "RealManage Association Fees", BillerCategory.HOUSING, "Community association management billing", "10-Digit Account Number"),
        Biller("biller-089", "Progress Residential Homes", BillerCategory.HOUSING, "Single-family rental home lease payments", "9-Digit Tenant Number"),
        Biller("biller-090", "Invitation Homes Rent", BillerCategory.HOUSING, "Suburban single-family home lease portal", "10-Digit Customer ID"),

        // Services & Retail (91-100)
        Biller("biller-091", "Waste Management (WM)", BillerCategory.OTHER, "Residential & commercial trash collection", "12-Digit Customer ID"),
        Biller("biller-092", "Republic Services Waste", BillerCategory.OTHER, "Municipal recycling & waste management", "10-Digit Account Number"),
        Biller("biller-093", "ADT Security Systems", BillerCategory.OTHER, "Home intrusion alarm monitoring service", "9-Digit ADT Account"),
        Biller("biller-094", "Vivint Smart Home Security", BillerCategory.OTHER, "Smart home automation & security systems", "10-Digit Account ID"),
        Biller("biller-095", "SimpliSafe Home Security", BillerCategory.OTHER, "DIY wireless security monitoring plans", "10-Digit Customer Number"),
        Biller("biller-096", "Culligan Water Conditioning", BillerCategory.OTHER, "Home water softener & filtration service", "10-Digit Account Code"),
        Biller("biller-097", "Terminix Pest Control", BillerCategory.OTHER, "Residential termite & pest extermination", "10-Digit Customer ID"),
        Biller("biller-098", "Orkin Pest Protection", BillerCategory.OTHER, "Commercial & home pest control service", "9-Digit Account Number"),
        Biller("biller-099", "TruGreen Lawn Care", BillerCategory.OTHER, "Lawn fertilization & weed control service", "10-Digit Account Code"),
        Biller("biller-100", "Rent-A-Center Appliance", BillerCategory.OTHER, "Electronics, furniture & appliance rental", "10-Digit Contract ID")
    )
}
