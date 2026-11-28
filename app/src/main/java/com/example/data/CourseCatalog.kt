package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class Lesson(
    val id: String,
    val title: String,
    val subjectTag: String,
    val durationMinutes: Int,
    val summary: String,
    val keyPoints: List<String>,
    val quickRevisionFact: String
)

data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val instructor: String,
    val medium: String,
    @DrawableRes val bannerRes: Int,
    val highlightTag: String,
    val lessons: List<Lesson>,
    val bannerUrl: String? = null,
    val isCustom: Boolean = false
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Quiz(
    val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val difficulty: String,
    val questions: List<QuizQuestion>,
    val isCustom: Boolean = false
)

object CourseCatalog {
    val categories = listOf(
        "All",
        "SSC & Railway",
        "UPSC / PCS",
        "Banking",
        "NEET / JEE",
        "State Exams"
    )

    val courses: List<Course> = listOf(
        Course(
            id = "ssc_cgl_foundation",
            title = "SSC CGL & CHSL Foundation Batch",
            subtitle = "Complete Tier-1 & Tier-2 Maths, Reasoning & GK with short tricks",
            category = "SSC & Railway",
            instructor = "Ankit Sharma Sir",
            medium = "Hinglish",
            bannerRes = R.drawable.img_course_govt,
            highlightTag = "Most Popular",
            lessons = listOf(
                Lesson(
                    id = "ssc_l1",
                    title = "Percentage & Fraction Ratio Tricks",
                    subjectTag = "Quantitative Aptitude",
                    durationMinutes = 35,
                    summary = "Master fast fraction-to-percentage conversions used in 40% of SSC arithmetic questions.",
                    keyPoints = listOf(
                        "Memorize key reciprocals: 1/6 = 16.67%, 1/7 = 14.28%, 1/8 = 12.5%, 1/9 = 11.11%, 1/11 = 9.09%.",
                        "Successive Percentage Change formula: Net % = x + y + (xy / 100).",
                        "If price rises by R%, reduce consumption by [R / (100 + R)] x 100% to keep expenditure constant.",
                        "For ratio scaling, convert percentages directly into initial:final fractions (e.g., +25% means 4 -> 5)."
                    ),
                    quickRevisionFact = "Shortcut: An increase of 20% followed by a decrease of 20% ALWAYS yields a net 4% decrease (x^2 / 100)."
                ),
                Lesson(
                    id = "ssc_l2",
                    title = "Time, Speed & Train Problems",
                    subjectTag = "Quantitative Aptitude",
                    durationMinutes = 40,
                    summary = "Solve relative speed, platform crossing, and average speed questions in under 30 seconds.",
                    keyPoints = listOf(
                        "Unit conversion: km/h to m/s -> multiply by 5/18. m/s to km/h -> multiply by 18/5.",
                        "Relative speed in same direction = |S1 - S2|; in opposite direction = S1 + S2.",
                        "When a train crosses a pole, distance = Length of train. When crossing a platform, distance = Train + Platform.",
                        "Average speed for equal distances at speeds a and b = 2ab / (a + b)."
                    ),
                    quickRevisionFact = "Remember: 36 km/h = 10 m/s, 54 km/h = 15 m/s, 72 km/h = 20 m/s, 90 km/h = 25 m/s."
                ),
                Lesson(
                    id = "ssc_l3",
                    title = "Syllogism & Venn Diagram Logic",
                    subjectTag = "Reasoning",
                    durationMinutes = 30,
                    summary = "Eliminate guesswork in syllogism statements using the clean 100-50 and minimal Venn method.",
                    keyPoints = listOf(
                        "'All A are B' implies 'Some B are A', never 'All B are A'.",
                        "'No A is B' is completely reversible: 'No B is A' is always true.",
                        "Either-Or case needs: both conclusions individually false, same subject/predicate, and one positive + one negative pair.",
                        "A 'Possibility' conclusion is true whenever at least one valid Venn diagram satisfies it without breaking statements."
                    ),
                    quickRevisionFact = "Golden Rule: Two particular ('Some') statements never produce a definite universal ('All/No') conclusion."
                ),
                Lesson(
                    id = "ssc_l4",
                    title = "Static GK: Classical Dances & Rivers",
                    subjectTag = "General Awareness",
                    durationMinutes = 25,
                    summary = "High-yield static GK facts frequently asked across SSC CGL, CPO, and Railway NTPC shifts.",
                    keyPoints = listOf(
                        "8 Classical Dances: Bharatanatyam (TN), Kathak (UP), Kathakali & Mohiniyattam (Kerala), Kuchipudi (AP), Odissi (Odisha), Manipuri (Manipur), Sattriya (Assam).",
                        "West-flowing Peninsular Rivers (estuary-forming): Narmada, Tapi, Mahi, Sabarmati.",
                        "East-flowing Peninsular Rivers (delta-forming): Mahanadi, Godavari (Dakshin Ganga), Krishna, Kaveri.",
                        "Sattriya was recognized by Sangeet Natak Akademi in the year 2000 (founded by Srimanta Sankardev)."
                    ),
                    quickRevisionFact = "Exam Favourite: Majuli, the world's largest river island, lies on the Brahmaputra river in Assam."
                )
            )
        ),
        Course(
            id = "upsc_polity_gs",
            title = "Indian Polity & Constitution (NCERT + Laxmikanth)",
            subtitle = "Articles, Fundamental Rights, Parliament & Amendments made crystal clear",
            category = "UPSC / PCS",
            instructor = "Dr. Rajesh Verma",
            medium = "Bilingual",
            bannerRes = R.drawable.img_course_govt,
            highlightTag = "Top Rated",
            lessons = listOf(
                Lesson(
                    id = "upsc_l1",
                    title = "Preamble & Salient Features of Constitution",
                    subjectTag = "Indian Polity",
                    durationMinutes = 45,
                    summary = "Understand the soul of the Indian Constitution, borrowed features, and landmark Supreme Court cases.",
                    keyPoints = listOf(
                        "42nd Amendment Act (1976) added three words to the Preamble: Socialist, Secular, and Integrity.",
                        "Kesavananda Bharati Case (1973) established the 'Basic Structure Doctrine' and held Preamble is part of the Constitution.",
                        "Borrowed Features: Parliamentary system (UK), Fundamental Rights (USA), DPSP (Ireland), Concurrent List (Australia), Fundamental Duties (USSR).",
                        "Adopted on 26 November 1949 (Constitution Day) and enforced on 26 January 1950."
                    ),
                    quickRevisionFact = "Preamble has been amended ONLY ONCE in Indian constitutional history — by the 42nd Amendment Act, 1976."
                ),
                Lesson(
                    id = "upsc_l2",
                    title = "Fundamental Rights (Articles 12 to 35)",
                    subjectTag = "Indian Polity",
                    durationMinutes = 50,
                    summary = "Article-by-article breakdown of Part III rights and the five Constitutional Writs.",
                    keyPoints = listOf(
                        "6 Fundamental Rights: Equality (14-18), Freedom (19-22), Against Exploitation (23-24), Religion (25-28), Cultural & Educational (29-30), Remedies (32).",
                        "Article 32 (Right to Constitutional Remedies) was called 'Heart and Soul of the Constitution' by Dr. B. R. Ambedkar.",
                        "5 Writs: Habeas Corpus, Mandamus, Prohibition, Certiorari, Quo Warranto.",
                        "Right to Property was removed as a Fundamental Right by the 44th Amendment (1978) and moved to Article 300A."
                    ),
                    quickRevisionFact = "Articles 15, 16, 19, 29, and 30 are available ONLY to Indian citizens (not foreigners)."
                ),
                Lesson(
                    id = "upsc_l3",
                    title = "Union Parliament: Lok Sabha & Rajya Sabha",
                    subjectTag = "Indian Polity",
                    durationMinutes = 42,
                    summary = "Compare legislative powers, Money Bills, Joint Sitting, and parliamentary motions.",
                    keyPoints = listOf(
                        "Money Bill (Article 110) can ONLY be introduced in Lok Sabha with prior President recommendation; Speaker's decision is final.",
                        "Rajya Sabha is a permanent house (1/3rd members retire every 2 years); cannot amend or reject a Money Bill beyond 14 days.",
                        "Joint Sitting (Article 108) is summoned by the President and presided over by the Lok Sabha Speaker (not valid for Money/Constitutional Amendment Bills).",
                        "Quorum for either house is 1/10th of the total membership."
                    ),
                    quickRevisionFact = "Article 79 = Parliament, Article 80 = Rajya Sabha, Article 81 = Lok Sabha (Trick: SA-RA-LA)."
                )
            )
        ),
        Course(
            id = "neet_bio_ncert",
            title = "NEET Biology NCERT Line-by-Line",
            subtitle = "High-weightage Human Physiology, Genetics & Cell Biology crisp notes",
            category = "NEET / JEE",
            instructor = "Dr. Meera Nair",
            medium = "English",
            bannerRes = R.drawable.img_course_science,
            highlightTag = "NCERT Focus",
            lessons = listOf(
                Lesson(
                    id = "neet_l1",
                    title = "Cell: The Unit of Life & Organelles",
                    subjectTag = "Biology",
                    durationMinutes = 38,
                    summary = "Prokaryotic vs Eukaryotic structures, endomembrane system, and semi-autonomous organelles.",
                    keyPoints = listOf(
                        "Endomembrane System includes ER, Golgi apparatus, Lysosomes, and Vacuoles (mitochondria & peroxisomes are excluded).",
                        "Mitochondria and Chloroplasts are semi-autonomous: contain 70S ribosomes and circular double-stranded DNA.",
                        "Ribosomes are non-membrane-bound organelles (70S in prokaryotes, 80S in eukaryotic cytoplasm).",
                        "Fluid Mosaic Model of plasma membrane was proposed by Singer and Nicolson (1972)."
                    ),
                    quickRevisionFact = "Remember: Lysosomes contain acid hydrolases active strictly at acidic pH (~5)."
                ),
                Lesson(
                    id = "neet_l2",
                    title = "Molecular Basis of Inheritance (DNA)",
                    subjectTag = "Genetics",
                    durationMinutes = 46,
                    summary = "DNA packaging, semi-conservative replication, transcription, and Lac Operon simplified.",
                    keyPoints = listOf(
                        "Chargaff's Rule: In dsDNA, A = T (2 H-bonds) and G = C (3 H-bonds); (A+G)/(T+C) = 1.",
                        "Meselson and Stahl (1958) proved semi-conservative DNA replication using heavy Nitrogen isotope 15N in E. coli.",
                        "DNA Polymerase polymerizes strictly in 5' -> 3' direction (leading strand continuous, lagging strand discontinuous Okazaki fragments).",
                        "Genetic code is triplet, degenerate, commaless, nearly universal; AUG is start codon (Methionine), UAA/UAG/UGA are stop codons."
                    ),
                    quickRevisionFact = "Histone proteins are rich in positively charged basic amino acids: Lysine and Arginine."
                ),
                Lesson(
                    id = "neet_l3",
                    title = "Human Circulatory System & ECG",
                    subjectTag = "Human Physiology",
                    durationMinutes = 35,
                    summary = "Cardiac cycle phases, SAN pacemaker, double circulation, and ECG wave interpretation.",
                    keyPoints = listOf(
                        "SA Node (Sino-Atrial Node) in upper right atrium is the natural pacemaker generating 70-75 impulses/min.",
                        "Cardiac Output = Stroke Volume (70 mL) x Heart Rate (72/min) ≈ 5040 mL (~5 Litres/min).",
                        "ECG Waves: P-wave = Atrial depolarization; QRS complex = Ventricular depolarization; T-wave = Ventricular repolarization.",
                        "First heart sound 'Lub' = closure of tricuspid & bicuspid valves; 'Dub' = closure of semilunar valves."
                    ),
                    quickRevisionFact = "Human cardiac cycle lasts 0.8 seconds (Joint diastole 0.4s, Atrial systole 0.1s, Ventricular systole 0.3s)."
                )
            )
        ),
        Course(
            id = "banking_quant_speed",
            title = "IBPS PO & SBI Clerk Speed Maths",
            subtitle = "Simplification, Number Series, DI & Banking Awareness Capsule",
            category = "Banking",
            instructor = "Neha Kulkarni Ma'am",
            medium = "Hinglish",
            bannerRes = R.drawable.img_course_science,
            highlightTag = "Speed Booster",
            lessons = listOf(
                Lesson(
                    id = "bank_l1",
                    title = "Vedic Multiplication & Approximation",
                    subjectTag = "Speed Maths",
                    durationMinutes = 28,
                    summary = "Cut calculation time in half for IBPS/SBI Prelims simplification and quadratic equations.",
                    keyPoints = listOf(
                        "Square of numbers ending in 5: n5^2 = [n x (n+1)] followed by 25 (e.g., 75^2 = 5625).",
                        "Base-100 Multiplication: 97 x 96 -> (-3)(-4) = 12, and 97 - 4 = 93 -> 9312.",
                        "Memorize squares up to 35 and cubes up to 20 for instant number series recognition.",
                        "In approximation questions, round to nearest whole integer before applying BODMAS."
                    ),
                    quickRevisionFact = "Tip: Multiply any number by 25 quickly by dividing by 4 and multiplying by 100."
                ),
                Lesson(
                    id = "bank_l2",
                    title = "RBI Monetary Policy & Banking Terms",
                    subjectTag = "Banking Awareness",
                    durationMinutes = 32,
                    summary = "Repo, Reverse Repo, CRR, SLR, and inflation tools asked in SBI/IBPS Mains & Interviews.",
                    keyPoints = listOf(
                        "Repo Rate: Short-term rate at which commercial banks borrow from RBI against government securities.",
                        "CRR (Cash Reserve Ratio): % of NDTL kept as cash with RBI (earns zero interest).",
                        "SLR (Statutory Liquidity Ratio): % of NDTL maintained by banks themselves in liquid assets (cash, gold, G-Secs).",
                        "To curb inflation, RBI raises Repo Rate / CRR to absorb excess liquidity from the economy."
                    ),
                    quickRevisionFact = "RBI was established on 1 April 1935 on the recommendation of the Hilton Young Commission."
                ),
                Lesson(
                    id = "bank_l3",
                    title = "Data Interpretation: Pie & Bar Charts",
                    subjectTag = "Data Interpretation",
                    durationMinutes = 35,
                    summary = "Avoid full multiplications in Pie Charts by working directly with degree-to-percent ratios.",
                    keyPoints = listOf(
                        "Full circle = 360° = 100%, so 18° = 5% and 3.6° = 1%.",
                        "When finding ratio or % difference between two slices of the SAME pie chart, ignore the total base value completely.",
                        "Always check units on Y-axis (thousands, lakhs, percentages) before starting calculations.",
                        "Use visual estimation first to eliminate 2-3 far-off options immediately."
                    ),
                    quickRevisionFact = "Shortcut: To convert degrees to percentage, multiply by 5/18 (e.g., 72° x 5/18 = 20%)."
                )
            )
        ),
        Course(
            id = "state_gk_special",
            title = "State GK & History Marathon (RAS / Patwari / Police)",
            subtitle = "Forts, Folk Culture, Geography & Modern Indian History crisp capsule",
            category = "State Exams",
            instructor = "Mahendra Singh Sir",
            medium = "Hinglish",
            bannerRes = R.drawable.img_course_govt,
            highlightTag = "Exam Special",
            lessons = listOf(
                Lesson(
                    id = "state_l1",
                    title = "UNESCO Hill Forts & Heritage Culture",
                    subjectTag = "Art & Culture",
                    durationMinutes = 32,
                    summary = "Complete overview of India's historic forts, folk music traditions, and UNESCO sites.",
                    keyPoints = listOf(
                        "6 Hill Forts of Rajasthan added to UNESCO World Heritage List (2013): Chittorgarh, Kumbhalgarh, Ranthambore, Gagron, Amer, Jaisalmer (Trick: Chiku-Gajar-Aam).",
                        "Kumbhalgarh Fort features the second-longest continuous wall in the world (~36 km), built by Rana Kumbha.",
                        "Gagron Fort (Jhalawar) is a famous Jal Durg (water fort) at the confluence of Ahu and Kali Sindh rivers.",
                        "Kalbeliya folk songs and dances were inscribed on UNESCO's Intangible Cultural Heritage list in 2010."
                    ),
                    quickRevisionFact = "Memory Trick for 6 UNESCO Hill Forts: CHI (Chittor), KU (Kumbhalgarh), GA (Gagron), JA (Jaisalmer), R (Ranthambore), AAM (Amer)."
                ),
                Lesson(
                    id = "state_l2",
                    title = "1857 Revolt & Indian National Movement",
                    subjectTag = "Modern History",
                    durationMinutes = 40,
                    summary = "Chronological timeline from 1857 uprising to 1947 Independence for all State & SSC exams.",
                    keyPoints = listOf(
                        "1857 Revolt began on 10 May 1857 at Meerut; key leaders: Rani Lakshmibai (Jhansi), Kunwar Singh (Bihar), Begum Hazrat Mahal (Lucknow), Nana Saheb (Kanpur).",
                        "Indian National Congress founded in 1885 in Bombay (President: W. C. Bonnerjee, Founder: A. O. Hume).",
                        "Gandhian Era Milestones: Champaran (1917), Non-Cooperation (1920), Dandi March / Civil Disobedience (1930), Quit India Movement (August 1942).",
                        "Subhas Chandra Bose founded Forward Bloc in 1939 and reorganized Azad Hind Fauj."
                    ),
                    quickRevisionFact = "Chronology Tip: C-A-K (Champaran 1917 -> Ahmedabad Mill 1918 -> Kheda 1918)."
                ),
                Lesson(
                    id = "state_l3",
                    title = "Indian Geography: Passes, Soils & Crops",
                    subjectTag = "Geography",
                    durationMinutes = 34,
                    summary = "Essential Himalayan passes, major soil types, and Rabi vs Kharif crop patterns.",
                    keyPoints = listOf(
                        "Key Himalayan Passes: Zoji La (Ladakh), Rohtang & Shipki La (Himachal), Nathu La & Jelep La (Sikkim), Bomdi La (Arunachal).",
                        "Black Soil (Regur) is ideal for Cotton cultivation and has high moisture retention (Deccan Trap).",
                        "Alluvial Soil covers ~40% of India's landmass (Northern Plains) — Khadar (new) is more fertile than Bhangar (old).",
                        "Kharif crops (Monsoon): Rice, Maize, Cotton, Soyabean. Rabi crops (Winter): Wheat, Mustard, Barley, Gram."
                    ),
                    quickRevisionFact = "Remember: 'Regur' is the local name for Black Cotton Soil."
                )
            )
        )
    )

    val quizzes: List<Quiz> = listOf(
        Quiz(
            id = "daily_current_affairs",
            title = "Daily GK & Static Booster",
            category = "General Awareness",
            durationMinutes = 5,
            difficulty = "Easy - Medium",
            questions = listOf(
                QuizQuestion(
                    id = "q_gk_1",
                    question = "Which Constitutional Amendment added the words 'Socialist', 'Secular', and 'Integrity' to the Preamble?",
                    options = listOf("40th Amendment", "42nd Amendment", "44th Amendment", "52nd Amendment"),
                    correctIndex = 1,
                    explanation = "The 42nd Constitutional Amendment Act of 1976 (often called the Mini-Constitution) added Socialist, Secular, and Integrity to the Preamble."
                ),
                QuizQuestion(
                    id = "q_gk_2",
                    question = "Which of the following is a west-flowing peninsular river that forms an estuary?",
                    options = listOf("Godavari", "Krishna", "Narmada", "Kaveri"),
                    correctIndex = 2,
                    explanation = "Narmada and Tapi flow westward through rift valleys into the Arabian Sea and form estuaries rather than deltas."
                ),
                QuizQuestion(
                    id = "q_gk_3",
                    question = "Sattriya classical dance belongs to which Indian state?",
                    options = listOf("Manipur", "Odisha", "Assam", "Kerala"),
                    correctIndex = 2,
                    explanation = "Sattriya originated in the Vaishnava monasteries (Sattras) of Assam and was popularized by Srimanta Sankardev."
                ),
                QuizQuestion(
                    id = "q_gk_4",
                    question = "Who called Article 32 the 'Heart and Soul of the Indian Constitution'?",
                    options = listOf("Jawaharlal Nehru", "Dr. B. R. Ambedkar", "Dr. Rajendra Prasad", "Sardar Vallabhbhai Patel"),
                    correctIndex = 1,
                    explanation = "Dr. B. R. Ambedkar described Article 32 (Right to Constitutional Remedies) as the heart and soul of the Constitution."
                ),
                QuizQuestion(
                    id = "q_gk_5",
                    question = "On which commission's recommendation was the Reserve Bank of India (RBI) established in 1935?",
                    options = listOf("Simon Commission", "Hilton Young Commission", "Sarkaria Commission", "Mandal Commission"),
                    correctIndex = 1,
                    explanation = "RBI was set up on April 1, 1935 following the recommendations of the Royal Commission on Indian Currency and Finance (Hilton Young Commission)."
                )
            )
        ),
        Quiz(
            id = "ssc_maths_sprint",
            title = "SSC Quant & Speed Maths Sprint",
            category = "SSC & Railway",
            durationMinutes = 6,
            difficulty = "Medium",
            questions = listOf(
                QuizQuestion(
                    id = "q_math_1",
                    question = "A train runs at 72 km/h. What is its speed in metres per second (m/s)?",
                    options = listOf("15 m/s", "20 m/s", "25 m/s", "18 m/s"),
                    correctIndex = 1,
                    explanation = "To convert km/h to m/s, multiply by 5/18: 72 x (5/18) = 4 x 5 = 20 m/s."
                ),
                QuizQuestion(
                    id = "q_math_2",
                    question = "If a number is first increased by 20% and then decreased by 20%, what is the net percentage change?",
                    options = listOf("No change", "4% increase", "4% decrease", "2% decrease"),
                    correctIndex = 2,
                    explanation = "Using x + y + xy/100: (+20) + (-20) + (20 x -20)/100 = -4%, i.e., a 4% decrease."
                ),
                QuizQuestion(
                    id = "q_math_3",
                    question = "What is the square of 75 using the Vedic ending-in-5 trick?",
                    options = listOf("5425", "5625", "5225", "6225"),
                    correctIndex = 1,
                    explanation = "Multiply 7 by (7 + 1) = 7 x 8 = 56, then append 25 to get 5625."
                ),
                QuizQuestion(
                    id = "q_math_4",
                    question = "In a pie chart, a sector of 72 degrees represents what percentage of the total?",
                    options = listOf("15%", "20%", "25%", "18%"),
                    correctIndex = 1,
                    explanation = "Percentage = (72 / 360) x 100 = 20% (or simply 72 x 5/18 = 20%)."
                ),
                QuizQuestion(
                    id = "q_math_5",
                    question = "A car goes from A to B at 40 km/h and returns from B to A at 60 km/h. Find the average speed.",
                    options = listOf("50 km/h", "48 km/h", "45 km/h", "52 km/h"),
                    correctIndex = 1,
                    explanation = "For equal distances, Average Speed = 2ab / (a + b) = (2 x 40 x 60) / 100 = 48 km/h."
                )
            )
        ),
        Quiz(
            id = "neet_science_capsule",
            title = "General Science & NEET Biology Quiz",
            category = "NEET / JEE",
            durationMinutes = 5,
            difficulty = "Medium",
            questions = listOf(
                QuizQuestion(
                    id = "q_sci_1",
                    question = "Which organelle is NOT part of the eukaryotic endomembrane system?",
                    options = listOf("Golgi apparatus", "Lysosome", "Mitochondria", "Endoplasmic Reticulum"),
                    correctIndex = 2,
                    explanation = "Mitochondria, chloroplasts, and peroxisomes are excluded because their functions are not coordinated with the ER-Golgi-Lysosome-Vacuole system."
                ),
                QuizQuestion(
                    id = "q_sci_2",
                    question = "Which structure is known as the natural pacemaker of the human heart?",
                    options = listOf("AV Node", "SA Node", "Purkinje Fibres", "Bundle of His"),
                    correctIndex = 1,
                    explanation = "The Sino-Atrial (SA) Node initiates the rhythmic contractile activity of the heart at 70-75 beats per minute."
                ),
                QuizQuestion(
                    id = "q_sci_3",
                    question = "Which of the following is the universal start codon that codes for Methionine?",
                    options = listOf("UAA", "UGA", "AUG", "UAG"),
                    correctIndex = 2,
                    explanation = "AUG has dual functions: it initiates translation and codes for Methionine. UAA, UAG, and UGA are stop codons."
                ),
                QuizQuestion(
                    id = "q_sci_4",
                    question = "In an ECG, the QRS complex represents which cardiac event?",
                    options = listOf("Atrial depolarization", "Ventricular depolarization", "Ventricular repolarization", "Joint diastole"),
                    correctIndex = 1,
                    explanation = "P-wave = Atrial depolarization; QRS complex = Ventricular depolarization; T-wave = Ventricular repolarization."
                ),
                QuizQuestion(
                    id = "q_sci_5",
                    question = "Which soil is locally known as 'Regur' and is best suited for cotton cultivation?",
                    options = listOf("Alluvial Soil", "Laterite Soil", "Black Soil", "Red Soil"),
                    correctIndex = 2,
                    explanation = "Black soil (Regur) of the Deccan Plateau retains moisture well and is ideal for growing cotton."
                )
            )
        )
    )

    fun findCourse(courseId: String): Course? = courses.find { it.id == courseId }

    fun findLesson(courseId: String, lessonId: String): Lesson? =
        findCourse(courseId)?.lessons?.find { it.id == lessonId }

    fun findQuiz(quizId: String): Quiz? = quizzes.find { it.id == quizId }
}
