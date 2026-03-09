package com.lautaro.library.data;

import com.lautaro.library.model.*;
import com.lautaro.library.model.enums.Role;
import com.lautaro.library.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Loads initial mock data into the database when the application starts.
 *
 * <p>This class implements {@link CommandLineRunner} so it runs automatically
 * after the Spring Boot application context is initialized.</p>
 *
 * <p>The loader inserts sample data used for development and testing,
 * including:</p>
 *
 * <ul>
 *     <li>Default users (ADMIN and USER)</li>
 *     <li>Categories and genres</li>
 *     <li>Books with cover images</li>
 *     <li>Posts with price and stock</li>
 *     <li>A sample shopping cart with items</li>
 * </ul>
 *
 * <p>Data is only inserted if the database is empty to avoid duplicating records.</p>
 */
@Configuration
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final GenreRepository genreRepository;
    private final BookRepository bookRepository;
    private final PostRepository postRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Generates a book cover image URL using the OpenLibrary cover service.
     *
     * @param isbn13 book ISBN identifier
     * @return URL of the book cover image
     */
    private static String cover(String isbn13) {
        return "https://covers.openlibrary.org/b/isbn/" + isbn13 + "-L.jpg";
    }

    /**
     * Inserts mock data into the database on application startup.
     *
     * <p>This method populates the database with users, categories, genres,
     * books, posts and a sample cart. If users already exist in the database,
     * the loader does nothing.</p>
     *
     * @param args application startup arguments
     */
    @Override
    public void run(String... args) {

        if (userRepository.count() > 0) return;

        // =========================
        // USERS
        // =========================
        User admin = new User();
        admin.setRole(Role.ROLE_ADMIN);
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@test.com");
        admin.setPassword(passwordEncoder.encode("1234"));
        admin.setPhone(123456789L);
        userRepository.save(admin);

        User user = new User();
        user.setRole(Role.ROLE_USER);
        user.setFirstName("Ana");
        user.setLastName("Martinez");
        user.setEmail("ana@test.com");
        user.setPassword(passwordEncoder.encode("1234"));
        user.setPhone(987654321L);
        userRepository.save(user);

        // =========================
        // CATEGORIES (max 8)
        // =========================
        Category novela       = categoryRepository.save(new Category(null, "Novela"));
        Category clasicos     = categoryRepository.save(new Category(null, "Clásicos"));
        Category fantasia     = categoryRepository.save(new Category(null, "Fantasía"));
        Category cienciaFic   = categoryRepository.save(new Category(null, "Ciencia ficción"));
        Category misterio     = categoryRepository.save(new Category(null, "Misterio / Thriller"));
        Category historia     = categoryRepository.save(new Category(null, "Historia"));
        Category autoayuda    = categoryRepository.save(new Category(null, "Desarrollo personal"));
        Category tecnologia   = categoryRepository.save(new Category(null, "Tecnología"));

        // =========================
        // GENRES (max 8)
        // =========================
        Genre realismoMagico  = genreRepository.save(new Genre(null, "Realismo mágico"));
        Genre distopia        = genreRepository.save(new Genre(null, "Distopía"));
        Genre juvenil         = genreRepository.save(new Genre(null, "Juvenil"));
        Genre thrillerHist    = genreRepository.save(new Genre(null, "Thriller histórico"));
        Genre fantasiaClasica = genreRepository.save(new Genre(null, "Fantasía clásica"));
        Genre spaceOpera      = genreRepository.save(new Genre(null, "Space opera"));
        Genre ensayo          = genreRepository.save(new Genre(null, "Ensayo"));
        Genre programacion    = genreRepository.save(new Genre(null, "Programación"));

        Book b1 = bookRepository.save(new Book(null,
                "Cien años de soledad", "Gabriel García Márquez",
                "La historia de la familia Buendía en Macondo.",
                cover("9780307474728"), novela, realismoMagico));

        Book b2 = bookRepository.save(new Book(null,
                "Crónica de una muerte anunciada", "Gabriel García Márquez",
                "Un crimen anunciado y un pueblo que mira hacia otro lado.",
                cover("9789871138012"), novela, fantasiaClasica));

        Book b3 = bookRepository.save(new Book(null,
                "El nombre de la rosa", "Umberto Eco",
                "Misterio en una abadía medieval: lógica, libros y poder.",
                cover("9789872060954"), misterio, thrillerHist));

        Book b4 = bookRepository.save(new Book(null,
                "1984", "George Orwell",
                "Una distopía sobre vigilancia, control y verdad.",
                cover("9780451524935"), clasicos, distopia));

        Book b5 = bookRepository.save(new Book(null,
                "El Principito", "Antoine de Saint-Exupéry",
                "Fábula poética sobre amistad, amor y responsabilidad.",
                cover("9780156012195"), clasicos, juvenil));

        Book b6 = bookRepository.save(new Book(null,
                "Harry Potter y la piedra filosofal", "J.K. Rowling",
                "El inicio del mundo mágico en Hogwarts.",
                cover("9781408855652"), fantasia, juvenil));

        Book b7 = bookRepository.save(new Book(null,
                "El Hobbit", "J.R.R. Tolkien",
                "Aventura clásica en la Tierra Media.",
                cover("9780618260300"), fantasia, fantasiaClasica));

        Book b8 = bookRepository.save(new Book(null,
                "Dune", "Frank Herbert",
                "Política, religión y ecología en un clásico de la ciencia ficción.",
                cover("9780441172719"), cienciaFic, spaceOpera));

        Book b9 = bookRepository.save(new Book(null,
                "Sapiens", "Yuval Noah Harari",
                "Un recorrido por la historia de la humanidad.",
                cover("9781846558238"), historia, ensayo));

        Book b10 = bookRepository.save(new Book(null,
                "Atomic Habits", "James Clear",
                "Cómo construir hábitos buenos y romper los malos.",
                cover("9780735211292"), autoayuda, ensayo));

        Book b11 = bookRepository.save(new Book(null,
                "Clean Code", "Robert C. Martin",
                "Buenas prácticas para escribir código mantenible.",
                cover("9780132350884"), tecnologia, programacion));

        Book b12 = bookRepository.save(new Book(null,
                "You Don’t Know JS: Up & Going", "Kyle Simpson",
                "Introducción a conceptos clave de JavaScript.",
                cover("9781491924464"), tecnologia, programacion));

        // =========================
        // POSTS (precio + stock + active + featured)
        // =========================
        Post p1  = postRepository.save(new Post(null, b1,  BigDecimal.valueOf(18990), 30, true, true));
        Post p2  = postRepository.save(new Post(null, b2,  BigDecimal.valueOf(12990), 20, true, false));
        Post p3  = postRepository.save(new Post(null, b3,  BigDecimal.valueOf(22990),  26, true, true));
        Post p4  = postRepository.save(new Post(null, b4,  BigDecimal.valueOf(15990), 50, true, false));
        Post p5  = postRepository.save(new Post(null, b5,  BigDecimal.valueOf(11990), 20, true, true));
        Post p6  = postRepository.save(new Post(null, b6,  BigDecimal.valueOf(17990), 45, true, true));
        Post p7  = postRepository.save(new Post(null, b7,  BigDecimal.valueOf(16990), 32, true, false));
        Post p8  = postRepository.save(new Post(null, b8,  BigDecimal.valueOf(24990),  28, true, false));
        Post p9  = postRepository.save(new Post(null, b9,  BigDecimal.valueOf(25990),  39, true, false));
        Post p10 = postRepository.save(new Post(null, b10, BigDecimal.valueOf(19990), 46, true, false));
        Post p11 = postRepository.save(new Post(null, b11, BigDecimal.valueOf(32990),  36, true, false));
        Post p12 = postRepository.save(new Post(null, b12, BigDecimal.valueOf(21990), 21, true, false));

        // =========================
        // CART (sin findAll/get)
        // =========================
        Cart cart = cartRepository.save(new Cart(null, user, new ArrayList<>(), LocalDateTime.now()));

        CartItem ci1 = new CartItem(null, cart, p6, 1);
        CartItem ci2 = new CartItem(null, cart, p5, 2);

        cartItemRepository.save(ci1);
        cartItemRepository.save(ci2);

        System.out.println("🔥 Mock data (biblioteca) loaded successfully");
    }
}