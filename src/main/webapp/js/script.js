/* =========================================
   KRANTHI NURSING HOME
   JAVASCRIPT
========================================= */


/* =========================================
   MOBILE NAVIGATION MENU
========================================= */

const menuToggle = document.getElementById("menuToggle");
const navLinks = document.getElementById("navLinks");

if (menuToggle && navLinks) {

    // Initial accessibility settings
    menuToggle.setAttribute("aria-expanded", "false");
    menuToggle.setAttribute("aria-label", "Open navigation menu");
    menuToggle.setAttribute("aria-controls", "navLinks");

    // Close mobile menu
    function closeMenu() {

        navLinks.classList.remove("show");

        menuToggle.setAttribute("aria-expanded", "false");
        menuToggle.setAttribute("aria-label", "Open navigation menu");

        menuToggle.innerHTML = '<i class="fas fa-bars"></i>';
    }

    // Open mobile menu
    function openMenu() {

        navLinks.classList.add("show");

        menuToggle.setAttribute("aria-expanded", "true");
        menuToggle.setAttribute("aria-label", "Close navigation menu");

        menuToggle.innerHTML = '<i class="fas fa-times"></i>';
    }

    // Toggle menu button
    menuToggle.addEventListener("click", function (event) {

        event.stopPropagation();

        const isOpen = navLinks.classList.contains("show");

        if (isOpen) {
            closeMenu();
        } else {
            openMenu();
        }

    });

    // Close menu after clicking a navigation link
    navLinks.querySelectorAll("a").forEach(function (link) {

        link.addEventListener("click", function () {
            closeMenu();
        });

    });

    // Close menu when clicking outside
    document.addEventListener("click", function (event) {

        if (
            !navLinks.contains(event.target) &&
            !menuToggle.contains(event.target)
        ) {
            closeMenu();
        }

    });

    // Close menu when pressing Escape
    document.addEventListener("keydown", function (event) {

        if (
            event.key === "Escape" &&
            navLinks.classList.contains("show")
        ) {
            closeMenu();
            menuToggle.focus();
        }

    });

}


/* =========================================
   LANGUAGE TRANSLATIONS
========================================= */

const translations = {

    en: {

        home: "Home",
        about: "About Us",
        services: "Services",
        doctors: "Doctors",
        contact: "Contact",
        book: "Book Appointment",

        badge: "✓ Caring for Your Health",
        hero1: "Your Health",
        hero2: "Our",

        heroText: "Quality healthcare, compassionate support and patient-focused medical services for a healthier community.",

        ourServices: "Our Services",

        healthcare: "Healthcare",
        patientCare: "Patient Care",
        support: "Support",
        patientFirst: "Patient First",
        care: "Care",
        community: "Community Health",

        aboutBadge: "About Our Hospital",
        aboutTitle: "Welcome to Kranthi Nursing Home",

        aboutText: "Kranthi Nursing Home is located in Addanki, Prakasam District, Andhra Pradesh. This website is a demonstration of how patients can access hospital information, explore healthcare services and request appointments online.",

        contactHospital: "Contact Hospital",

        servicesTitle: "Our Healthcare Services",

        service1: "General Consultation",
        service1Text: "Professional medical consultations, health assessments and guidance for your everyday healthcare needs.",

        service2: "Patient Care",
        service2Text: "Compassionate patient assistance, attentive nursing support and care throughout the treatment journey.",

        service3: "Maternity Care",
        service3Text: "Dedicated maternal and newborn care, supporting mothers with compassionate attention during every stage of motherhood.",

        service4: "Medical Support",
        service4Text: "Reliable healthcare assistance, medical guidance and support to help patients make informed decisions.",

        doctorsTitle: "Meet Our Doctors",

        environmentTitle: "Hospital Facilities",

        contactTitle: "We're Here to Help You",
        contactText: "Contact Kranthi Nursing Home for hospital information and appointment enquiries.",

        address: "Address",
        phone: "Phone",
        call: "Call Hospital",

        locationTitle: "Find Our Location",

        appointmentTitle: "Book Your Appointment",
        appointmentText: "Interested in visiting the hospital? Contact us for appointment enquiries.",
        appointmentButton: "Contact for Appointment"

    },


    te: {

        home: "హోమ్",
        about: "మా గురించి",
        services: "సేవలు",
        doctors: "వైద్యులు",
        contact: "సంప్రదించండి",
        book: "అపాయింట్‌మెంట్ బుక్ చేయండి",

        badge: "✓ మీ ఆరోగ్యమే మా లక్ష్యం",
        hero1: "మీ ఆరోగ్యం",
        hero2: "మా",

        heroText: "ఆరోగ్యకరమైన సమాజం కోసం నాణ్యమైన వైద్య సేవలు మరియు రోగులకు సహాయక సంరక్షణ.",

        ourServices: "మా సేవలు",

        healthcare: "ఆరోగ్య సంరక్షణ",
        patientCare: "రోగుల సంరక్షణ",
        support: "సహాయం",
        patientFirst: "రోగులే ముఖ్యం",
        care: "సంరక్షణ",
        community: "సమాజ ఆరోగ్యం",

        aboutBadge: "మా ఆసుపత్రి గురించి",
        aboutTitle: "క్రాంతి నర్సింగ్ హోమ్‌కు స్వాగతం",

        aboutText: "క్రాంతి నర్సింగ్ హోమ్ ఆంధ్రప్రదేశ్‌లోని ప్రకాశం జిల్లా అద్దంకిలో ఉంది. ఈ వెబ్‌సైట్ ఆసుపత్రి సమాచారం, వైద్య సేవలు మరియు అపాయింట్‌మెంట్ వివరాలను తెలుసుకోవడానికి రూపొందించిన డెమో వెబ్‌సైట్.",

        contactHospital: "ఆసుపత్రిని సంప్రదించండి",

        servicesTitle: "మా సేవలు",

        service1: "సాధారణ వైద్య సంప్రదింపు",
        service1Text: "సాధారణ ఆరోగ్య సమస్యలకు వైద్య సంప్రదింపు మరియు మార్గదర్శకత్వం.",

        service2: "రోగుల సంరక్షణ",
        service2Text: "రోగులకు అవసరమైన సహాయం మరియు ఆరోగ్య సంరక్షణ.",

        service3: "మాతృత్వ సంరక్షణ",
        service3Text: "మహిళల ఆరోగ్యం మరియు మాతృత్వానికి సంబంధించిన సమాచారం.",

        service4: "వైద్య సహాయం",
        service4Text: "ఆరోగ్య సహాయం మరియు రోగులకు మార్గదర్శకత్వం.",

        doctorsTitle: "మా వైద్యులు",

        environmentTitle: "ఆసుపత్రి సదుపాయాలు",

        contactTitle: "మీకు సహాయం చేయడానికి మేమున్నాము",
        contactText: "ఆసుపత్రి సమాచారం మరియు అపాయింట్‌మెంట్ వివరాల కోసం సంప్రదించండి.",

        address: "చిరునామా",
        phone: "ఫోన్",
        call: "ఆసుపత్రికి కాల్ చేయండి",

        locationTitle: "మా ప్రదేశాన్ని కనుగొనండి",

        appointmentTitle: "మీ అపాయింట్‌మెంట్ బుక్ చేసుకోండి",
        appointmentText: "ఆసుపత్రిని సందర్శించాలనుకుంటున్నారా? అపాయింట్‌మెంట్ కోసం మమ్మల్ని సంప్రదించండి.",
        appointmentButton: "అపాయింట్‌మెంట్ కోసం సంప్రదించండి"

    },


    hi: {

        home: "होम",
        about: "हमारे बारे में",
        services: "सेवाएं",
        doctors: "डॉक्टर",
        contact: "संपर्क करें",
        book: "अपॉइंटमेंट बुक करें",

        badge: "✓ आपके स्वास्थ्य की देखभाल",
        hero1: "आपका स्वास्थ्य",
        hero2: "हमारी",

        heroText: "स्वस्थ समुदाय के लिए गुणवत्तापूर्ण स्वास्थ्य सेवाएं और रोगियों की देखभाल।",

        ourServices: "हमारी सेवाएं",

        healthcare: "स्वास्थ्य सेवा",
        patientCare: "रोगी देखभाल",
        support: "सहायता",
        patientFirst: "रोगी प्रथम",
        care: "देखभाल",
        community: "सामुदायिक स्वास्थ्य",

        aboutBadge: "हमारे अस्पताल के बारे में",
        aboutTitle: "क्रांति नर्सिंग होम में आपका स्वागत है",

        aboutText: "क्रांति नर्सिंग होम आंध्र प्रदेश के प्रकाशम जिले के अड्डांकी में स्थित है। यह वेबसाइट अस्पताल की जानकारी, स्वास्थ्य सेवाओं और अपॉइंटमेंट की जानकारी प्राप्त करने के लिए एक डेमो वेबसाइट है।",

        contactHospital: "अस्पताल से संपर्क करें",

        servicesTitle: "हमारी सेवाएं",

        service1: "सामान्य परामर्श",
        service1Text: "सामान्य स्वास्थ्य समस्याओं के लिए चिकित्सा परामर्श और मार्गदर्शन।",

        service2: "रोगी देखभाल",
        service2Text: "रोगियों के लिए सहायता और स्वास्थ्य देखभाल।",

        service3: "मातृत्व देखभाल",
        service3Text: "महिलाओं के स्वास्थ्य और मातृत्व संबंधी सहायता।",

        service4: "चिकित्सा सहायता",
        service4Text: "स्वास्थ्य सहायता और रोगियों के लिए मार्गदर्शन।",

        doctorsTitle: "हमारे डॉक्टर",

        environmentTitle: "अस्पताल की सुविधाएं",

        contactTitle: "हम आपकी सहायता के लिए यहां हैं",
        contactText: "अस्पताल की जानकारी और अपॉइंटमेंट के लिए संपर्क करें।",

        address: "पता",
        phone: "फोन",
        call: "अस्पताल को कॉल करें",

        locationTitle: "हमारा स्थान खोजें",

        appointmentTitle: "अपना अपॉइंटमेंट बुक करें",
        appointmentText: "अस्पताल आना चाहते हैं? अपॉइंटमेंट के लिए हमसे संपर्क करें।",
        appointmentButton: "अपॉइंटमेंट के लिए संपर्क करें"

    }

};


/* =========================================
   CHANGE WEBSITE LANGUAGE
========================================= */

function changeLanguage() {

    const selectedLanguage =
        document.getElementById("languageSelect").value;

    const texts = translations[selectedLanguage];

    if (!texts) {
        return;
    }

    document.documentElement.lang = selectedLanguage;

    document.querySelectorAll("[data-i18n]").forEach(function (element) {

        const key = element.getAttribute("data-i18n");

        if (Object.prototype.hasOwnProperty.call(texts, key)) {

            element.textContent = texts[key];

        }

    });

}


/* =========================================
   LANGUAGE SELECT EVENT
========================================= */

const languageSelect = document.getElementById("languageSelect");

if (languageSelect) {

    languageSelect.addEventListener("change", changeLanguage);

}


/* =========================================
   PATIENT REGISTRATION VALIDATION
========================================= */

const registrationForm = document.querySelector(".registration-form");

if (registrationForm) {

    registrationForm.addEventListener("submit", function (event) {

        const password = document.getElementById("password").value;

        const confirmPassword = document.getElementById("confirmPassword").value;

        // Check password match
        if (password !== confirmPassword) {

            event.preventDefault();

            alert("Password and Confirm Password do not match!");

            document.getElementById("confirmPassword").focus();

            return;

        }

        // Check minimum password length
        if (password.length < 8) {

            event.preventDefault();

            alert("Password must contain at least 8 characters.");

            document.getElementById("password").focus();

            return;

        }

    });

}


/* =========================================
   PATIENT APPOINTMENT VALIDATION
========================================= */

// Get appointment form elements
const appointmentForm = document.querySelector(".appointment-form");

const appointmentDate = document.getElementById("appointmentDate");


// SET TODAY AS MINIMUM APPOINTMENT DATE

if (appointmentDate) {

    const today = new Date();

    const year = today.getFullYear();

    const month = String(today.getMonth() + 1).padStart(2, "0");

    const day = String(today.getDate()).padStart(2, "0");

    const todayDate = `${year}-${month}-${day}`;

    appointmentDate.setAttribute("min", todayDate);

}


// VALIDATE APPOINTMENT FORM

if (appointmentForm) {

    appointmentForm.addEventListener("submit", function (event) {

        const selectedDate = appointmentDate.value;

        const hour = document.querySelector(
            "[name='appointmentHour']"
        ).value;

        const minute = document.querySelector(
            "[name='appointmentMinute']"
        ).value;

        const period = document.querySelector(
            "[name='appointmentPeriod']"
        ).value;

        const reason = document.getElementById("reason").value.trim();


        // CHECK DATE
        if (!selectedDate) {

            event.preventDefault();

            alert("Please select an appointment date.");

            return;

        }


        // PREVENT PAST DATE
        if (selectedDate < appointmentDate.min) {

            event.preventDefault();

            alert("Please select today or a future date.");

            return;

        }


        // CHECK TIME
        if (!hour || !minute || !period) {

            event.preventDefault();

            alert("Please select appointment hour, minute and AM/PM.");

            return;

        }


        // CHECK REASON
        if (!reason) {

            event.preventDefault();

            alert("Please enter the reason for your appointment.");

            return;

        }


        // CHECK REASON LENGTH
        if (reason.length > 255) {

            event.preventDefault();

            alert("Reason must not exceed 255 characters.");

            return;

        }

    });

}