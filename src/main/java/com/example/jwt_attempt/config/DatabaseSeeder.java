package com.example.jwt_attempt.config;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.jwt_attempt.model.entity.Author;
import com.example.jwt_attempt.model.entity.Genre;
import com.example.jwt_attempt.model.entity.Manga;
import com.example.jwt_attempt.model.entity.Status;
import com.example.jwt_attempt.model.security.ERole;
import com.example.jwt_attempt.model.security.Role;
import com.example.jwt_attempt.model.security.User;
import com.example.jwt_attempt.repository.AuthorRepository;
import com.example.jwt_attempt.repository.GenreRepository;
import com.example.jwt_attempt.repository.MangaRepository;
import com.example.jwt_attempt.repository.StatusRepository;
import com.example.jwt_attempt.repository.security.RoleRepository;
import com.example.jwt_attempt.repository.security.UserRepository;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final MangaRepository mangaRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final StatusRepository statusRepository;

    public DatabaseSeeder(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
            MangaRepository mangaRepository, AuthorRepository authorRepository, GenreRepository genreRepository,
            StatusRepository statusRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.mangaRepository = mangaRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.statusRepository = statusRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedRoles();
        seedUsers();
        seedCatalog();
    }

    private void seedRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role(ERole.ROLE_ADMIN));
            roleRepository.save(new Role(ERole.ROLE_MODERATOR));
            roleRepository.save(new Role(ERole.ROLE_USER));
        }
    }

    private void seedUsers() {
        // 1. haojie (All roles)
        if (!userRepository.existsByUsername("haojie")) {
            User user = new User("haojie", "haojie@haojie.dev", passwordEncoder.encode("Haojie2002"));
            Set<Role> roles = new HashSet<>();
            roles.add(roleRepository.findByName(ERole.ROLE_ADMIN).orElseThrow());
            roles.add(roleRepository.findByName(ERole.ROLE_MODERATOR).orElseThrow());
            roles.add(roleRepository.findByName(ERole.ROLE_USER).orElseThrow());
            user.setRoles(roles);
            userRepository.save(user);
        }

        // 2. admin (All roles)
        if (!userRepository.existsByUsername("admin")) {
            User user = new User("admin", "admin@haojie.dev", passwordEncoder.encode("admin123"));
            Set<Role> roles = new HashSet<>();
            roles.add(roleRepository.findByName(ERole.ROLE_ADMIN).orElseThrow());
            roles.add(roleRepository.findByName(ERole.ROLE_MODERATOR).orElseThrow());
            roles.add(roleRepository.findByName(ERole.ROLE_USER).orElseThrow());
            user.setRoles(roles);
            userRepository.save(user);
        }

        // 3. moderator (MODERATOR, USER)
        if (!userRepository.existsByUsername("moderator")) {
            User user = new User("moderator", "mod@haojie.dev", passwordEncoder.encode("moderator"));
            Set<Role> roles = new HashSet<>();
            roles.add(roleRepository.findByName(ERole.ROLE_MODERATOR).orElseThrow());
            roles.add(roleRepository.findByName(ERole.ROLE_USER).orElseThrow());
            user.setRoles(roles);
            userRepository.save(user);
        }

        // 4. user (USER)
        if (!userRepository.existsByUsername("user")) {
            User user = new User("user", "usr@haojie.dev", passwordEncoder.encode("12345678"));
            Set<Role> roles = new HashSet<>();
            roles.add(roleRepository.findByName(ERole.ROLE_USER).orElseThrow());
            user.setRoles(roles);
            userRepository.save(user);
        }
    }

    private void seedCatalog() {
        if (mangaRepository.count() == 0) {
            // Authors
            Author miura = authorRepository.save(new Author("Kentarou Miura"));
            Author oda = authorRepository.save(new Author("Eiichiro Oda"));
            Author aka = authorRepository.save(new Author("Akasaka Aka"));
            Author toriyama = authorRepository.save(new Author("Akira Toriyama"));
            Author tezuka = authorRepository.save(new Author("Osamu Tezuka"));
            Author kishimoto = authorRepository.save(new Author("Masashi Kishimoto"));
            Author urasawa = authorRepository.save(new Author("Naoki Urasawa"));
            Author ito = authorRepository.save(new Author("Junji Ito"));
            Author inoue = authorRepository.save(new Author("Takehiko Inoue"));
            Author hirohiko = authorRepository.save(new Author("Araki Hirohiko"));
            Author togashi = authorRepository.save(new Author("Yushihiro Togashi"));

            // Genres
            Genre action = genreRepository.save(new Genre("Action"));
            Genre adventure = genreRepository.save(new Genre("Adventure"));
            Genre romance = genreRepository.save(new Genre("Romance"));
            Genre sports = genreRepository.save(new Genre("Sports"));
            Genre sliceOfLife = genreRepository.save(new Genre("Slice of Life"));
            Genre comedy = genreRepository.save(new Genre("Comedy"));
            Genre drama = genreRepository.save(new Genre("Drama"));
            Genre fantasy = genreRepository.save(new Genre("Fantasy"));
            Genre isekai = genreRepository.save(new Genre("Isekai"));
            Genre horror = genreRepository.save(new Genre("Horror"));
            Genre josei = genreRepository.save(new Genre("Josei"));
            Genre seinen = genreRepository.save(new Genre("Seinen"));
            Genre shonen = genreRepository.save(new Genre("Shonen"));
            Genre shojo = genreRepository.save(new Genre("Shojo"));

            // Status
            Status ongoing = statusRepository.save(new Status("Ongoing"));
            Status completed = statusRepository.save(new Status("Completed"));
            Status hiatus = statusRepository.save(new Status("Hiatus"));
            Status cancelled = statusRepository.save(new Status("Cancelled"));

            // Manga 1: Berserk
            Manga berserk = new Manga();
            berserk.setTitle("Berserker");
            berserk.setDescription(
                    "Guts, a former mercenary now known as the Black Swordsman, is out for revenge. After a tumultuous childhood, he finally finds someone he respects and believes he can trust, only to have everything fall apart when this person takes away everything important to Guts for the purpose of fulfilling his own desires. Now marked for death, Guts becomes condemned to a fate in which he is relentlessly pursued by demonic beings.\n\nSetting out on a dreadful quest riddled with misfortune, Guts, armed with a massive sword and monstrous strength, will let nothing stop him, not even death itself, until he is finally able to take the head of the one who stripped him—and his loved one—of their humanity.");
            berserk.setReleaseDate(LocalDate.of(1989, 8, 25));
            berserk.setCoverImage("https://cdn.myanimelist.net/images/manga/1/157897l.jpg");
            berserk.setStatus(ongoing);
            berserk.setAuthors(new HashSet<>(Arrays.asList(miura)));
            berserk.setGenres(new HashSet<>(Arrays.asList(action, adventure, fantasy, horror, seinen))); // IDs: 1, 2,
                                                                                                         // 8, 10, 12
                                                                                                         // (mapped
                                                                                                         // roughly from
                                                                                                         // data.sql)
            mangaRepository.save(berserk);

            // Manga 2: One Piece
            Manga onePiece = new Manga();
            onePiece.setTitle("One Piece");
            onePiece.setDescription(
                    "Gol D. Roger, a man referred to as the King of the Pirates, is set to be executed by the World Government. But just before his demise, he confirms the existence of a great treasure, One Piece, located somewhere within the vast ocean known as the Grand Line. Announcing that One Piece can be claimed by anyone worthy enough to reach it, the King of the Pirates is executed and the Great Age of Pirates begins.\n\nTwenty-two years later, a young man by the name of Monkey D. Luffy is ready to embark on his own adventure, searching for One Piece and striving to become the new King of the Pirates. Armed with just a straw hat, a small boat, and an elastic body, he sets out on a fantastic journey to gather his own crew and a worthy ship that will take them across the Grand Line to claim the greatest status on the high seas.");
            onePiece.setReleaseDate(LocalDate.of(1997, 7, 22));
            onePiece.setCoverImage("https://cdn.myanimelist.net/images/manga/2/253146l.jpg");
            onePiece.setStatus(ongoing);
            onePiece.setAuthors(new HashSet<>(Arrays.asList(oda)));
            onePiece.setGenres(new HashSet<>(Arrays.asList(action, adventure, fantasy)));
            mangaRepository.save(onePiece);

            // Manga 3: Kaguya-sama
            Manga kaguya = new Manga();
            kaguya.setTitle("Kaguya-sama: Love Is War");
            kaguya.setDescription(
                    "Considered a genius due to having the highest grades in the country, Miyuki Shirogane leads the prestigious Shuchiin Academys student council as its president, working alongside the beautiful and wealthy vice president Kaguya Shinomiya. The two are often regarded as the perfect couple by students despite them not being in any sort of romantic relationship.\n\nHowever, the truth is that after spending so much time together, the two have developed feelings for one another; unfortunately, neither is willing to confess, as doing so would be a sign of weakness. With their pride as elite students on the line, Miyuki and Kaguya embark on a quest to do whatever is necessary to get a confession out of the other. Through their daily antics, the battle of love begins!");
            kaguya.setReleaseDate(LocalDate.of(2015, 5, 19));
            kaguya.setCoverImage("https://cdn.myanimelist.net/images/manga/3/188896l.jpg");
            kaguya.setStatus(completed);
            kaguya.setAuthors(new HashSet<>(Arrays.asList(aka)));
            kaguya.setGenres(new HashSet<>(Arrays.asList(romance, comedy)));
            mangaRepository.save(kaguya);

            // Manga 4: Dragon Ball
            Manga dragonBall = new Manga();
            dragonBall.setTitle("Dragon Ball");
            dragonBall.setDescription(
                    "Bulma, a headstrong 16-year-old girl, is on a quest to find the mythical Dragon Balls—seven scattered magic orbs that grant the finder a single wish. She has but one desire in mind: a perfect boyfriend. On her journey, Bulma stumbles upon Gokuu Son, a powerful orphan who has only ever known one human besides her. Gokuu possesses one of the Dragon Balls, it being a memento from his late grandfather. In exchange for it, Bulma invites Gokuu to be a companion in her travels.\n\nBy Bulmas side, Gokuu discovers a world completely alien to him. Powerful enemies embark on their own pursuits of the Dragon Balls, pushing Gokuu beyond his limits in order to protect Bulma and their growing circle of allies. However, Gokuu has secrets unbeknownst to even himself; the incredible strength within him stems from a mysterious source, one that threatens the many people he grows to hold dear.\n\nAs his prowess in martial arts flourishes, Gokuu attracts stronger opponents whose villainous plans could collapse beneath his might. He undertakes the endless venture of combat training to defend his loved ones and the fate of the planet itself.");
            dragonBall.setReleaseDate(LocalDate.of(1984, 11, 20)); // Corrected date roughly
            dragonBall.setCoverImage("https://cdn.myanimelist.net/images/manga/1/267793l.jpg");
            dragonBall.setStatus(completed);
            dragonBall.setAuthors(new HashSet<>(Arrays.asList(toriyama)));
            dragonBall.setGenres(new HashSet<>(Arrays.asList(action, adventure, fantasy)));
            mangaRepository.save(dragonBall);

            // Manga 5: Naruto
            Manga naruto = new Manga();
            naruto.setTitle("Naruto");
            naruto.setDescription(
                    "Whenever Naruto Uzumaki proclaims that he will someday become the Hokage—a title bestowed upon the best ninja in the Village Hidden in the Leaves—no one takes him seriously. Since birth, Naruto has been shunned and ridiculed by his fellow villagers. But their contempt isnt because Naruto is loud-mouthed, mischievous, or because of his ineptitude in the ninja arts, but because there is a demon inside him. Prior to Narutos birth, the powerful and deadly Nine-Tailed Fox attacked the village. In order to stop the rampage, the Fourth Hokage sacrificed his life to seal the demon inside the body of the newborn Naruto.\n\nAnd so when he is assigned to Team 7—along with his new teammates Sasuke Uchiha and Sakura Haruno, under the mentorship of veteran ninja Kakashi Hatake—Naruto is forced to work together with other people for the first time in his life. Through undergoing vigorous training and taking on challenging missions, Naruto must learn what it means to work in a team and carve his own route toward becoming a full-fledged ninja recognized by his village.");
            naruto.setReleaseDate(LocalDate.of(1999, 9, 21));
            naruto.setCoverImage("https://cdn.myanimelist.net/images/manga/3/249658l.jpg");
            naruto.setStatus(completed);
            naruto.setAuthors(new HashSet<>(Arrays.asList(kishimoto)));
            naruto.setGenres(new HashSet<>(Arrays.asList(action, adventure, fantasy)));
            mangaRepository.save(naruto);

            // Manga 6: Vagabond
            Manga vagabond = new Manga();
            vagabond.setTitle("Vagabond");
            vagabond.setDescription(
                    "In 16th-century Japan, Shinmen Takezou is a wild, rough young man in both his appearance and his actions. His aggressive nature has won him the collective reproach and fear of his village, leading him and his best friend, Matahachi Honiden, to run away in search of something grander than provincial life. The pair enlist in the Toyotomi army, yearning for glory—but when the Toyotomi suffer a crushing defeat at the hands of the Tokugawa Clan at the Battle of Sekigahara, the friends barely make it out alive.\n\nAfter the two are separated, Shinmen returns home on a self-appointed mission to notify the Hon-iden family of Matahachis survival. He instead finds himself a wanted criminal, framed for his friends supposed murder based on his history of violence. Upon being captured, he is strung up on a tree and left to die. An itinerant monk, the distinguished Takuan Soho, takes pity on the \"devil child,\" secretly freeing Shinmen and christening him with a new name to avoid pursuit by the authorities: Musashi Miyamoto.\n\nVagabond is the fictitious retelling of the life of one of Japans most renowned swordsmen, the \"Sword Saint\" Musashi Miyamoto—his rise from a swordsman with no desire other than to become \"Invincible Under the Heavens\" to an enlightened warrior who slowly learns of the importance of close friends, self-reflection, and life itself.");
            vagabond.setReleaseDate(LocalDate.of(1998, 9, 3));
            vagabond.setCoverImage("https://cdn.myanimelist.net/images/manga/1/259070l.jpg");
            vagabond.setStatus(hiatus);
            vagabond.setAuthors(new HashSet<>(Arrays.asList(inoue)));
            vagabond.setGenres(new HashSet<>(Arrays.asList(action, adventure)));
            mangaRepository.save(vagabond);
        }
    }
}
