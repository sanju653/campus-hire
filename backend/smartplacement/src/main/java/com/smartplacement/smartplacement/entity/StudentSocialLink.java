package com.smartplacement.smartplacement.entity;



import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_social_links", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "platform"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSocialLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SocialPlatform platform;

    @Column(nullable = false)
    private String url;

    public enum SocialPlatform {
        LINKEDIN,
        GITHUB,
        LEETCODE,
        CODEFORCES,
        HACKERRANK,
        PORTFOLIO,
        OTHER
    }
}
