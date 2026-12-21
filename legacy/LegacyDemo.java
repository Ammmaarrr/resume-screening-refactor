package legacy;

public class LegacyDemo {
    public static void main(String[] args) {
        ResumeScreeningSystem s = new ResumeScreeningSystem();
        System.out.println("Sara (good)      -> " + s.screen("Sara", "sara@mail.com", "sara.pdf", "Java Spring SQL experience: 6 years masters", "java developer"));
        System.out.println("Ana (no skills)  -> " + s.screen("Ana", "ana@mail.com", "ana.pdf", "I am a hard worker and love to learn things", "java developer"));
        System.out.println("Bob (bad number) -> " + s.screen("Bob", "bob@mail.com", "bob.txt", "Java Spring SQL experience: lots of years", "java developer"));
        System.out.println("Zed (.exe)       -> " + s.screen("Zed", "zed@mail.com", "zed.exe", "Java Spring SQL experience: 9 years phd", "java developer"));
        System.out.println("Cy (new job type)-> " + s.screen("Cy", "cy@mail.com", "cy.txt", "Rust Go Kubernetes experience: 9 years phd", "devops engineer"));
    }
}
