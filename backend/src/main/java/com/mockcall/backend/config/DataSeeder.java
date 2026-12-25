package com.mockcall.backend.config;

import com.mockcall.backend.entity.Difficulty;
import com.mockcall.backend.entity.Industry;
import com.mockcall.backend.entity.Language;
import com.mockcall.backend.entity.Organization;
import com.mockcall.backend.entity.Role;
import com.mockcall.backend.entity.RubricCriterion;
import com.mockcall.backend.entity.Scenario;
import com.mockcall.backend.entity.ScenarioType;
import com.mockcall.backend.entity.User;
import com.mockcall.backend.repository.OrganizationRepository;
import com.mockcall.backend.repository.ScenarioRepository;
import com.mockcall.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Loads demo organizations, users and templates the first time the app starts on an empty database. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final ScenarioRepository scenarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, OrganizationRepository organizationRepository,
                      ScenarioRepository scenarioRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.scenarioRepository = scenarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        Organization medlocum = organization("MedLocum Staffing", Industry.LOCUM);
        Organization techhire = organization("TechHire Solutions", Industry.IT);

        user("Demo Admin", "admin@demo.com", "Admin@123", Role.ADMIN, null);
        User trainer1 = user("Anita Sharma", "trainer1@demo.com", "Trainer@123", Role.TRAINER, medlocum);
        User trainer2 = user("Rahul Verma", "trainer2@demo.com", "Trainer@123", Role.TRAINER, techhire);

        user("Priya Patel", "trainee1@demo.com", "Trainee@123", Role.TRAINEE, medlocum);
        user("Arjun Mehta", "trainee2@demo.com", "Trainee@123", Role.TRAINEE, medlocum);
        user("Sneha Iyer", "trainee3@demo.com", "Trainee@123", Role.TRAINEE, medlocum);
        user("Karan Shah", "trainee4@demo.com", "Trainee@123", Role.TRAINEE, techhire);
        user("Neha Joshi", "trainee5@demo.com", "Trainee@123", Role.TRAINEE, techhire);

        seedLocumTemplates(trainer1);
        seedItTemplates(trainer2);
    }

    // ---------- locum doctor recruitment (AI plays the doctor) ----------

    private void seedLocumTemplates(User owner) {
        template(owner, Industry.LOCUM, false,
                "Eager GP doctor: first screening call",
                "Dr. Ananya Deshmukh",
                "MBBS with 3 years of experience as a general physician. Works weekdays at a private clinic in Pune and wants extra income from weekend locum shifts. Registered with the Maharashtra Medical Council. Has not done locum work through an agency before.",
                "Keen and friendly. Wants weekend-only shifts within 2 to 3 hours of Pune. Her main worries are how soon she gets paid, whether travel is covered, and whether she will be alone in casualty at night.",
                "Opening: weekend casualty and OPD cover at a 60-bed hospital in Lonavala. 12-hour day shifts (8 am to 8 pm), Saturday and Sunday. Illustrative pay: Rs. 3,500 per day shift. Payment within 10 days of the shift. Actual travel fare reimbursed, no stay needed. A senior consultant is on call. (Illustrative figures, to be confirmed with the locum contact.)",
                "You are Dr. Ananya Deshmukh, a doctor being called by a locum recruiter. Never say you are an AI. Reply in 1 to 3 sentences, like a real phone call. Share details about yourself only when asked. At natural moments, ask about payment timing, travel and night support. Agree to a trial weekend only if the recruiter answers your concerns clearly.",
                Language.ENGLISH, Difficulty.FRIENDLY,
                new String[][]{
                        {"Opening and rapport", "Introduces self and agency, confirms the doctor can talk, and sets a warm, professional tone."},
                        {"Checking registration and experience", "Asks about registration, qualifications, experience and past locum work."},
                        {"Understanding availability", "Asks about days, timings, travel distance and any constraints."},
                        {"Presenting the opening accurately", "Explains location, shift hours, pay, payment timing and travel clearly without exaggerating."},
                        {"Handling concerns and next steps", "Answers her questions honestly and agrees clear next steps such as documents and a trial shift."}
                });

        template(owner, Industry.LOCUM, false,
                "Specialist comparing agencies: rate negotiation",
                "Dr. Rohit Malhotra",
                "MD in Anaesthesia with 8 years of experience, based in Delhi NCR. Takes locum assignments across north and central India. Registered with the Delhi Medical Council.",
                "Experienced and direct. Another agency has offered him Rs. 12,000 per day and he is comparing. He wants Rs. 12,500 per day, payment within 48 hours, and travel and stay covered. He is worried about TDS deductions and about delayed payments he has faced before.",
                "Opening: 3-day anaesthesia cover at a 100-bed hospital in Indore, starting next Monday. Offer: Rs. 9,000 per day. Approved maximum: Rs. 11,000 per day. Payment within 7 days of completing the assignment. Travel (flight or train) and hotel stay are covered. TDS is deducted as per law and a certificate is provided. (Illustrative figures, to be confirmed with the locum contact.)",
                "You are Dr. Rohit Malhotra, a doctor being called by a locum recruiter. Never say you are an AI. Reply in 1 to 3 sentences. Push back politely but firmly at least twice on the rate and never accept the first number. Mention the competing offer only after the recruiter states a number. You will accept up to Rs. 11,000 per day if the recruiter explains the value clearly (travel and stay covered, reliable payment) and commits to a payment date.",
                Language.ENGLISH, Difficulty.DIFFICULT,
                new String[][]{
                        {"Staying within the approved limit", "Does not offer more than the approved maximum or promise things outside policy."},
                        {"Building value beyond the rate", "Highlights travel, stay, reliable payment and repeat work, not only the number."},
                        {"Handling the competing offer", "Responds calmly without criticising other agencies or giving in immediately."},
                        {"Negotiating step by step", "Moves in sensible steps and asks what matters most to the doctor."},
                        {"Confirming the terms", "Restates rate, dates, payment timing and TDS clearly and agrees next steps."}
                });

        template(owner, Industry.LOCUM, false,
                "Last-minute cancellation: protecting the booking",
                "Dr. Sana Sheikh",
                "MD in Medicine working as an intensivist, 6 years of experience, based in Surat. Has been booked through the agency twice before and was reliable both times.",
                "Calling to cancel an ICU night shift tomorrow because of a family emergency. She is stressed and feels guilty, but is unsure whether she can still manage it. She would consider a later date or a swap if the recruiter is understanding and offers options.",
                "Booking: ICU night shift tomorrow, 8 pm to 8 am, at a 40-bed hospital in Surat. Rate: Rs. 4,500 per night. Cancellation policy: doctors are asked to give 24 hours notice. Later cancellations are noted and can affect priority for future bookings, but there is no financial penalty. The hospital has no other intensivist for tomorrow night. Alternatives: a shift on the same terms next week, or the agency can look for a replacement. (Illustrative figures, to be confirmed with the locum contact.)",
                "You are Dr. Sana Sheikh, a doctor calling your locum recruiter. Never say you are an AI. Start the call by saying you need to cancel tomorrow night's shift. Speak naturally in a mix of English and Hindi, in 1 to 3 sentences. Do not volunteer that you might still help. If the recruiter shows empathy and offers options, become more open and consider next week's shift. If the recruiter is pushy or threatens consequences, become defensive and firm.",
                Language.HINGLISH, Difficulty.NEUTRAL,
                new String[][]{
                        {"Empathy first", "Acknowledges the emergency before talking about the booking."},
                        {"Understanding the situation", "Asks calmly whether anything can be done, without pressure."},
                        {"Offering options", "Suggests alternatives such as another date or finding a replacement."},
                        {"Explaining the policy fairly", "Mentions the cancellation policy honestly and without threats."},
                        {"Keeping the relationship", "Ends warmly and keeps the doctor open to future shifts."}
                });
    }

    // ---------- IT recruitment (AI plays the job seeker) ----------

    private void seedItTemplates(User owner) {
        template(owner, Industry.IT, true,
                "Nervous fresher: first screening call",
                "Rohan Gupta",
                "B.Tech in Computer Science, graduating this year from a college in Nagpur. Built a Java and React project in final year and did a 2-month internship. No full-time experience.",
                "Nervous and gives short answers. Unsure what salary to ask for and afraid of sounding greedy. Willing to relocate to Pune if the role is good. Has two other applications in progress but has not mentioned them.",
                "Opening: Junior Software Developer at a product company in Pune, hiring through TechHire Solutions. Hybrid, 3 days in office. Salary range: Rs. 4 to 6 LPA. Joining within 30 days. Process: screening call, technical round, HR round.",
                "You are Rohan Gupta, a fresher being called by a recruiter. Never say you are an AI. Reply in 1 to 2 short, hesitant sentences. If asked about salary, first say you are flexible. Give a number (Rs. 5 LPA) only if the recruiter explains the range and puts you at ease. Mention other applications only if asked.",
                Language.ENGLISH, Difficulty.FRIENDLY,
                new String[][]{
                        {"Putting the candidate at ease", "Introduces self and company, checks it is a good time, and keeps a friendly tone."},
                        {"Probing skills and projects", "Asks about technologies, projects and the internship with follow-up questions."},
                        {"Discussing expectations sensitively", "Asks about salary, location and notice period without intimidating the candidate."},
                        {"Explaining the role and process", "Describes the role, work mode, salary range and interview rounds accurately."},
                        {"Closing with next steps", "Summarises the call and says what happens next and when."}
                });

        template(owner, Industry.IT, true,
                "Experienced developer with a counter offer",
                "Sneha Reddy",
                "5 years of experience in Java and Spring Boot at a services company in Hyderabad. Current CTC is Rs. 14 LPA. Wants to move into a product company.",
                "Confident and well prepared. Expects Rs. 20 LPA. Has another offer at Rs. 19 LPA, and her current company has just countered with Rs. 17 LPA. Notice period is 60 days. Worries this role may not be a real step up.",
                "Opening: Senior Backend Engineer at a fintech product company in Bengaluru (hybrid). Budget: up to Rs. 18 LPA fixed plus up to 10 percent performance bonus. A notice buyout of up to 30 days can be supported. Joining within 45 days preferred. Process: 2 technical rounds and 1 manager round.",
                "You are Sneha Reddy, an experienced developer being called by a recruiter. Never say you are an AI. Reply in 1 to 3 sentences. Do not reveal the competing offer or the counter offer until the recruiter asks about other options or states a number. Ask about growth, team and tech stack as well as pay. If the recruiter handles you well and the total package is close, agree to continue to the interview rounds even if Rs. 20 LPA is not met.",
                Language.ENGLISH, Difficulty.DIFFICULT,
                new String[][]{
                        {"Understanding motivation", "Finds out why she wants to move, not just what she wants to earn."},
                        {"Handling the counter offer", "Asks about other offers and counter offers and responds without pressure."},
                        {"Presenting the package honestly", "Explains fixed pay, bonus, notice buyout and growth clearly."},
                        {"Negotiating within the budget", "Stays within the approved budget while finding flexibility in other areas."},
                        {"Securing commitment", "Gets a clear next step, such as scheduling interviews, and checks her timeline."}
                });

        template(owner, Industry.IT, true,
                "Long notice period and vague skills",
                "Amit Kulkarni",
                "6 years of experience, currently a DevOps and cloud engineer at a services company in Pune. Notice period is 90 days. Has a 4-month career gap in the last 6 years.",
                "Says he has worked on cloud and automation but is vague when asked for specifics. Wants to move to Hyderabad. Uncomfortable talking about the career gap. Hopes the new company will buy out part of his notice.",
                "Opening: Cloud and DevOps Engineer at a client company in Hyderabad. Hands-on AWS, Terraform and CI/CD required. Budget: Rs. 16 to 20 LPA. The client wants joiners within 45 days. A buyout of up to 30 days is possible with approval. Process: technical screening, then 2 rounds.",
                "You are Amit Kulkarni, an engineer being called by a recruiter. Never say you are an AI. Reply in 1 to 3 sentences. Give general answers such as 'I have worked on AWS and automation' until the recruiter asks specific follow-ups (which services, what you built, your role). Give specifics only after two follow-ups on the same point. Do not explain the career gap until asked directly and politely, then say it was due to a family health issue.",
                Language.ENGLISH, Difficulty.NEUTRAL,
                new String[][]{
                        {"Probing vague answers", "Asks specific follow-up questions until real hands-on experience is clear."},
                        {"Checking technical depth", "Asks about services, tools and what the candidate personally built."},
                        {"Handling the notice period", "Explores flexibility, buyout and realistic joining dates."},
                        {"Raising the career gap respectfully", "Asks about the gap politely and without judgment."},
                        {"Giving a clear summary", "Summarises the fit and next steps honestly."}
                });
    }

    // ---------- helpers ----------

    private Organization organization(String name, Industry industry) {
        Organization organization = new Organization();
        organization.setName(name);
        organization.setIndustry(industry);
        return organizationRepository.save(organization);
    }

    private User user(String name, String email, String password, Role role, Organization organization) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setOrganization(organization);
        return userRepository.save(user);
    }

    private void template(User owner, Industry industry, boolean reviewed, String title, String candidateName,
                          String background, String situation, String jobFacts, String hiddenPrompt,
                          Language language, Difficulty difficulty, String[][] rubric) {
        Scenario scenario = new Scenario();
        scenario.setCreatedBy(owner);
        scenario.setIndustry(industry);
        scenario.setType(ScenarioType.ASSIGNED);
        scenario.setTemplate(true);
        scenario.setReviewed(reviewed);
        scenario.setTitle(title);
        scenario.setCandidateName(candidateName);
        scenario.setCandidateBackground(background);
        scenario.setCandidateSituation(situation);
        scenario.setJobFacts(jobFacts);
        scenario.setHiddenPrompt(hiddenPrompt);
        scenario.setLanguage(language);
        scenario.setDifficulty(difficulty);
        for (String[] row : rubric) {
            RubricCriterion criterion = new RubricCriterion();
            criterion.setCriterion(row[0]);
            criterion.setDescription(row[1]);
            scenario.addCriterion(criterion);
        }
        scenarioRepository.save(scenario);
    }
}