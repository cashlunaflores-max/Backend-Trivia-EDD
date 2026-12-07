package com.trivia.config;

import com.trivia.model.PreguntaEntity;
import com.trivia.repository.PreguntaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final PreguntaRepository repositorio;
    private final List<PreguntaEntity> datos = new ArrayList<>();

    public DatosIniciales(PreguntaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        cargar();
        List<PreguntaEntity> guardar = new ArrayList<>();
        for (PreguntaEntity p : datos) {
            Optional<PreguntaEntity> existente = repositorio.findByTexto(p.getTexto());
            if (existente.isEmpty()) {
                guardar.add(p);
            } else if (!p.getDificultad().equals(existente.get().getDificultad())) {
                existente.get().setDificultad(p.getDificultad());
                guardar.add(existente.get());
            }
        }
        repositorio.saveAll(guardar);
    }

    private void q(String texto, String a, String b, String c, String d, int correcta, String categoria, String dificultad) {
        datos.add(new PreguntaEntity(texto, a, b, c, d, correcta, categoria, dificultad));
    }

    private void cargar() {
        q("¿Cuál es la capital constitucional de Bolivia?", "Sucre", "La Paz", "Cochabamba", "Santa Cruz", 0, "Geografía", "easy");
        q("¿Cuál es la sede de gobierno de Bolivia?", "La Paz", "Sucre", "Cochabamba", "Oruro", 0, "Geografía", "easy");
        q("¿Cuál es el río más largo del mundo?", "Nilo", "Amazonas", "Yangtsé", "Misisipi", 1, "Geografía", "medium");
        q("¿Cuántos continentes hay?", "5", "6", "7", "8", 2, "Geografía", "easy");
        q("¿Cuál es el océano más grande?", "Atlántico", "Índico", "Ártico", "Pacífico", 3, "Geografía", "easy");
        q("¿Cuál es el país más grande del mundo por superficie?", "Rusia", "China", "Canadá", "Estados Unidos", 0, "Geografía", "medium");
        q("¿Qué lago es el más alto navegable del mundo?", "Titicaca", "Poopó", "Uyuni", "Maracaibo", 0, "Geografía", "medium");
        q("¿Cuál es la capital de Argentina?", "Montevideo", "Santiago", "Buenos Aires", "Lima", 2, "Geografía", "easy");
        q("¿Cuál es la capital de Perú?", "Quito", "Lima", "Bogotá", "Caracas", 1, "Geografía", "easy");
        q("¿Cuál es la capital de Brasil?", "Río de Janeiro", "São Paulo", "Brasilia", "Salvador", 2, "Geografía", "easy");
        q("¿Cuál es la capital de Japón?", "Osaka", "Kioto", "Nagoya", "Tokio", 3, "Geografía", "easy");
        q("¿Cuál es la capital de Australia?", "Sídney", "Canberra", "Melbourne", "Perth", 1, "Geografía", "medium");
        q("¿Cuál es la capital de Canadá?", "Toronto", "Vancouver", "Montreal", "Ottawa", 3, "Geografía", "easy");
        q("¿Cuál es la capital de Egipto?", "Alejandría", "El Cairo", "Luxor", "Giza", 1, "Geografía", "easy");
        q("¿Cuál es la capital de Francia?", "París", "Lyon", "Marsella", "Niza", 0, "Geografía", "easy");
        q("¿Cuál es la montaña más alta del mundo?", "Everest", "K2", "Aconcagua", "Kilimanjaro", 0, "Geografía", "medium");
        q("¿Cuál es la montaña más alta de América?", "Illimani", "Aconcagua", "Denali", "Chimborazo", 1, "Geografía", "hard");
        q("¿Cuál es el desierto cálido más grande del mundo?", "Gobi", "Sahara", "Atacama", "Kalahari", 1, "Geografía", "medium");
        q("¿Cuál es el salar más grande del mundo?", "Salar de Uyuni", "Salar de Atacama", "Salar de Coipasa", "Salar de Arizaro", 0, "Geografía", "medium");
        q("¿Cuál es el país con más habitantes del mundo?", "China", "India", "Estados Unidos", "Indonesia", 1, "Geografía", "medium");
        q("¿Cuántos países soberanos tiene Sudamérica?", "10", "11", "12", "13", 2, "Geografía", "hard");
        q("¿Qué país tiene forma de bota?", "España", "Italia", "Grecia", "Portugal", 1, "Geografía", "medium");
        q("¿Cuál es la cordillera más larga del mundo?", "Himalaya", "Rocosas", "Andes", "Alpes", 2, "Geografía", "medium");
        q("¿Cuál es el departamento más extenso de Bolivia?", "La Paz", "Beni", "Santa Cruz", "Potosí", 2, "Geografía", "hard");
        q("¿Cuántos departamentos tiene Bolivia?", "7", "8", "9", "10", 2, "Geografía", "easy");
        q("¿Qué estrecho separa España de Marruecos?", "Bósforo", "Gibraltar", "Magallanes", "Ormuz", 1, "Geografía", "hard");

        q("¿En qué año llegó el hombre a la Luna?", "1965", "1969", "1972", "1975", 1, "Historia", "medium");
        q("¿En qué año se fundó Bolivia?", "1809", "1810", "1825", "1830", 2, "Historia", "medium");
        q("¿Quién fue el primer presidente de Bolivia?", "Antonio José de Sucre", "Simón Bolívar", "Andrés de Santa Cruz", "José Ballivián", 1, "Historia", "hard");
        q("¿En qué año comenzó la Primera Guerra Mundial?", "1912", "1914", "1916", "1918", 1, "Historia", "medium");
        q("¿En qué año comenzó la Revolución Francesa?", "1769", "1789", "1799", "1812", 1, "Historia", "medium");
        q("¿En qué año llegó Colón a América?", "1492", "1500", "1453", "1519", 0, "Historia", "medium");
        q("¿En qué año terminó la Segunda Guerra Mundial?", "1939", "1943", "1945", "1950", 2, "Historia", "medium");
        q("¿En qué año cayó el Muro de Berlín?", "1979", "1985", "1989", "1991", 2, "Historia", "medium");
        q("¿Qué civilización construyó Machu Picchu?", "Inca", "Maya", "Azteca", "Tiwanaku", 0, "Historia", "medium");
        q("¿Cerca de qué lago se encuentra el sitio arqueológico de Tiwanaku?", "Lago Titicaca", "Lago Poopó", "Laguna Colorada", "Lago Uru Uru", 0, "Historia", "hard");
        q("¿Cuál es la fecha de la independencia de Bolivia?", "25 de mayo", "6 de agosto", "16 de julio", "9 de abril", 1, "Historia", "medium");
        q("¿En qué año comenzó la Guerra del Pacífico?", "1864", "1879", "1895", "1932", 1, "Historia", "hard");
        q("¿Con qué país se enfrentó Bolivia en la Guerra del Chaco?", "Chile", "Perú", "Paraguay", "Brasil", 2, "Historia", "hard");
        q("¿Qué civilización construyó las pirámides de Giza?", "Romana", "Griega", "Maya", "Egipcia", 3, "Historia", "easy");
        q("¿Cómo se conoce a Simón Bolívar?", "El Conquistador", "El Libertador", "El Inca", "El Emperador", 1, "Historia", "easy");
        q("¿En qué año ocurrió la Revolución Rusa de 1917?", "1905", "1914", "1917", "1921", 2, "Historia", "medium");
        q("¿Quién fue el primer hombre en pisar la Luna?", "Buzz Aldrin", "Neil Armstrong", "Yuri Gagarin", "Michael Collins", 1, "Historia", "medium");
        q("¿Quién fue el primer ser humano en viajar al espacio?", "Neil Armstrong", "John Glenn", "Alan Shepard", "Yuri Gagarin", 3, "Historia", "medium");

        q("¿Cuál es el planeta más cercano al Sol?", "Venus", "Marte", "Mercurio", "Tierra", 2, "Ciencia", "easy");
        q("¿Cuál es el planeta conocido como el planeta rojo?", "Marte", "Júpiter", "Saturno", "Neptuno", 0, "Ciencia", "easy");
        q("¿Cuál es el símbolo químico del oro?", "Ag", "Au", "Go", "Or", 1, "Ciencia", "easy");
        q("¿Cuál es la fórmula química del agua?", "HO", "H2O", "O2", "CO2", 1, "Ciencia", "easy");
        q("¿Cuántos huesos tiene el cuerpo humano adulto?", "186", "206", "226", "246", 1, "Ciencia", "hard");
        q("¿Qué gas respiramos principalmente para vivir?", "Nitrógeno", "Hidrógeno", "Oxígeno", "Helio", 2, "Ciencia", "easy");
        q("¿Cuál es la velocidad aproximada de la luz?", "150.000 km/s", "300.000 km/s", "500.000 km/s", "1.000.000 km/s", 1, "Ciencia", "medium");
        q("¿Cuál es el planeta más grande del sistema solar?", "Júpiter", "Saturno", "Neptuno", "Urano", 0, "Ciencia", "easy");
        q("¿Cuántos planetas tiene el sistema solar?", "7", "8", "9", "10", 1, "Ciencia", "easy");
        q("¿Quién formuló la teoría de la relatividad?", "Isaac Newton", "Galileo Galilei", "Albert Einstein", "Stephen Hawking", 2, "Ciencia", "medium");
        q("¿Qué órgano bombea la sangre en el cuerpo humano?", "Pulmón", "Corazón", "Hígado", "Riñón", 1, "Ciencia", "easy");
        q("¿Cuál es el principal gas de efecto invernadero?", "Oxígeno", "Nitrógeno", "Dióxido de carbono", "Argón", 2, "Ciencia", "medium");
        q("¿Cuál es el elemento más abundante del universo?", "Hidrógeno", "Helio", "Oxígeno", "Carbono", 0, "Ciencia", "hard");
        q("¿Cómo se llama el proceso por el cual las plantas producen su alimento?", "Respiración", "Digestión", "Fermentación", "Fotosíntesis", 3, "Ciencia", "medium");
        q("¿Cuál es la unidad de fuerza en el Sistema Internacional?", "Joule", "Newton", "Watt", "Pascal", 1, "Ciencia", "medium");
        q("¿Cuál es el satélite natural de la Tierra?", "Luna", "Fobos", "Europa", "Titán", 0, "Ciencia", "easy");
        q("¿Cuál es el pH de una sustancia neutra?", "0", "5", "7", "14", 2, "Ciencia", "hard");
        q("¿Cuál es el hueso más largo del cuerpo humano?", "Fémur", "Tibia", "Húmero", "Radio", 0, "Ciencia", "medium");
        q("¿Cuántos corazones tiene un pulpo?", "1", "2", "3", "4", 2, "Ciencia", "hard");
        q("¿A cuántos grados centígrados hierve el agua a nivel del mar?", "80", "90", "95", "100", 3, "Ciencia", "medium");
        q("¿Qué significa la sigla ADN?", "Ácido ribonucleico", "Ácido desoxirribonucleico", "Aminoácido nuclear", "Átomo de nitrógeno", 1, "Ciencia", "medium");
        q("¿Cuál es el mamífero más grande del mundo?", "Ballena azul", "Elefante africano", "Orca", "Cachalote", 0, "Ciencia", "medium");
        q("¿Quién descubrió la penicilina?", "Louis Pasteur", "Marie Curie", "Alexander Fleming", "Edward Jenner", 2, "Ciencia", "medium");
        q("¿Qué metal es líquido a temperatura ambiente?", "Plomo", "Mercurio", "Estaño", "Zinc", 1, "Ciencia", "medium");
        q("¿Cuál es la estrella más cercana a la Tierra?", "El Sol", "Sirio", "Alfa Centauri", "Polaris", 0, "Ciencia", "easy");
        q("¿Cuántos colores tiene el arcoíris?", "5", "6", "7", "8", 2, "Ciencia", "easy");

        q("¿Cuál es el lenguaje de programación creado por James Gosling?", "Python", "C#", "Java", "PHP", 2, "Tecnología", "medium");
        q("¿Qué significa HTML?", "HyperText Markup Language", "High Text Machine Language", "Hyper Tool Multi Language", "Home Text Markup Language", 0, "Tecnología", "medium");
        q("¿Qué empresa creó el sistema Android?", "Apple", "Android Inc.", "Microsoft", "Nokia", 1, "Tecnología", "medium");
        q("¿Qué significa la sigla CPU?", "Unidad Central de Procesamiento", "Unidad Constante de Poder", "Control Principal de Usuario", "Centro Personal de Uso", 0, "Tecnología", "medium");
        q("¿Quién fundó Microsoft junto a Paul Allen?", "Steve Jobs", "Bill Gates", "Mark Zuckerberg", "Elon Musk", 1, "Tecnología", "medium");
        q("¿Qué lenguaje recomienda Google como preferido para desarrollar en Android?", "Swift", "C#", "Kotlin", "Ruby", 2, "Tecnología", "hard");
        q("¿Qué significa SQL?", "Simple Query Language", "Standard Question Language", "Sequential Query Logic", "Structured Query Language", 3, "Tecnología", "medium");
        q("¿Cuál de estos es un framework de Java para crear APIs?", "Spring Boot", "Laravel", "Django", "Express", 0, "Tecnología", "medium");
        q("¿Qué comando de Git crea una copia local de un repositorio remoto?", "git push", "git clone", "git commit", "git init", 1, "Tecnología", "medium");
        q("¿Qué protocolo se usa para páginas web seguras?", "FTP", "HTTP", "HTTPS", "SMTP", 2, "Tecnología", "medium");
        q("¿Qué significa la sigla USB?", "Universal Serial Bus", "Unified System Board", "Ultra Speed Byte", "Universal Storage Box", 0, "Tecnología", "medium");
        q("¿Qué lenguaje se usa para dar estilo a las páginas web?", "HTML", "CSS", "SQL", "Java", 1, "Tecnología", "easy");
        q("¿Quién creó el núcleo Linux?", "Bill Gates", "Dennis Ritchie", "Steve Wozniak", "Linus Torvalds", 3, "Tecnología", "hard");
        q("¿Cuántos bits tiene un byte?", "4", "6", "8", "16", 2, "Tecnología", "easy");
        q("¿Qué significa la sigla API?", "Application Programming Interface", "Advanced Program Integration", "Applied Protocol Internet", "Automatic Program Input", 0, "Tecnología", "medium");

        q("¿Quién pintó la Mona Lisa?", "Miguel Ángel", "Leonardo da Vinci", "Rafael", "Van Gogh", 1, "Arte", "easy");
        q("¿Quién pintó La noche estrellada?", "Monet", "Picasso", "Van Gogh", "Dalí", 2, "Arte", "medium");
        q("¿Quién pintó el Guernica?", "Pablo Picasso", "Salvador Dalí", "Joan Miró", "Francisco de Goya", 0, "Arte", "medium");
        q("¿Quién pintó Las Meninas?", "Goya", "El Greco", "Velázquez", "Murillo", 2, "Arte", "hard");
        q("¿Cuál de estos es un instrumento andino de viento?", "Charango", "Quena", "Bombo", "Guitarra", 1, "Arte", "medium");
        q("¿Cuál de estas es una danza folclórica boliviana?", "Morenada", "Tango", "Flamenco", "Samba", 0, "Arte", "medium");
        q("¿De qué nacionalidad era Ludwig van Beethoven?", "Austriaco", "Italiano", "Alemán", "Francés", 2, "Arte", "hard");
        q("¿Quién compuso Las cuatro estaciones?", "Mozart", "Vivaldi", "Bach", "Chopin", 1, "Arte", "hard");

        q("¿Quién escribió Don Quijote de la Mancha?", "Miguel de Cervantes", "Lope de Vega", "Quevedo", "Góngora", 0, "Literatura", "medium");
        q("¿Quién escribió Cien años de soledad?", "Mario Vargas Llosa", "Gabriel García Márquez", "Julio Cortázar", "Jorge Luis Borges", 1, "Literatura", "medium");
        q("¿Quién escribió Romeo y Julieta?", "Cervantes", "William Shakespeare", "Dante Alighieri", "Goethe", 1, "Literatura", "medium");
        q("¿Quién escribió El Principito?", "Victor Hugo", "Julio Verne", "Albert Camus", "Antoine de Saint-Exupéry", 3, "Literatura", "medium");
        q("¿Quién se le atribuye la autoría de La Odisea?", "Homero", "Sófocles", "Virgilio", "Platón", 0, "Literatura", "hard");

        q("¿Cuál es el deporte más popular del mundo?", "Baloncesto", "Fútbol", "Tenis", "Béisbol", 1, "Deportes", "easy");
        q("¿Cada cuántos años se celebran los Juegos Olímpicos de verano?", "2", "3", "4", "5", 2, "Deportes", "medium");
        q("¿Cuántos jugadores componen un equipo de fútbol en cancha?", "9", "10", "11", "12", 2, "Deportes", "easy");
        q("¿Qué selección ganó el Mundial de Fútbol de 2022?", "Francia", "Argentina", "Croacia", "Brasil", 1, "Deportes", "medium");
        q("¿Qué selección tiene más Copas del Mundo?", "Brasil", "Alemania", "Italia", "Argentina", 0, "Deportes", "easy");
        q("¿Cuántos jugadores de un equipo de baloncesto están en cancha?", "4", "5", "6", "7", 1, "Deportes", "easy");
        q("¿En qué deporte se utiliza una raqueta y un volante?", "Tenis", "Squash", "Bádminton", "Pádel", 2, "Deportes", "medium");
        q("¿Cuántos kilómetros mide aproximadamente una maratón?", "21", "35", "42", "50", 2, "Deportes", "hard");
        q("¿Qué selección ganó la Copa América de 1963?", "Bolivia", "Perú", "Brasil", "Argentina", 0, "Deportes", "hard");
        q("¿Cuántos aros tiene el símbolo olímpico?", "4", "5", "6", "7", 1, "Deportes", "easy");
        q("¿Qué deporte practicó Michael Jordan?", "Béisbol", "Fútbol", "Tenis", "Baloncesto", 3, "Deportes", "easy");
        q("¿Qué países organizaron el Mundial de Fútbol de 2026?", "España y Portugal", "Estados Unidos, México y Canadá", "Qatar", "Rusia", 1, "Deportes", "medium");

        q("¿Cuál es el animal terrestre más grande?", "Rinoceronte", "Elefante africano", "Jirafa", "Hipopótamo", 1, "Naturaleza", "medium");
        q("¿Qué ave aparece en la parte superior del escudo de Bolivia?", "Cóndor", "Águila", "Halcón", "Loro", 0, "Naturaleza", "medium");
        q("¿Cuál es el ave voladora más grande de los Andes?", "Cóndor andino", "Flamenco", "Colibrí", "Tucán", 0, "Naturaleza", "medium");
        q("¿Cuál es el animal terrestre más rápido?", "León", "Guepardo", "Antílope", "Caballo", 1, "Naturaleza", "medium");
        q("¿Cuántas patas tiene una araña?", "4", "6", "10", "8", 3, "Naturaleza", "easy");
        q("¿Qué país alberga la mayor parte de la selva amazónica?", "Perú", "Colombia", "Brasil", "Bolivia", 2, "Naturaleza", "medium");
        q("¿De qué planta se obtiene el chocolate?", "Café", "Cacao", "Vainilla", "Maíz", 1, "Naturaleza", "easy");
        q("¿Cuál es el único mamífero capaz de volar?", "Ardilla voladora", "Colibrí", "Murciélago", "Lémur", 2, "Naturaleza", "medium");
        q("¿Qué cultivo es originario de los Andes?", "Papa", "Arroz", "Trigo", "Soya", 0, "Naturaleza", "medium");

        q("¿Cuánto es 12 x 12?", "122", "132", "144", "154", 2, "Matemáticas", "easy");
        q("¿Cuál es la raíz cuadrada de 81?", "7", "8", "9", "10", 2, "Matemáticas", "easy");
        q("¿Cuántos lados tiene un hexágono?", "5", "6", "7", "8", 1, "Matemáticas", "easy");
        q("¿Cuánto es el 15% de 200?", "20", "25", "30", "35", 2, "Matemáticas", "medium");
        q("¿Cuál es el valor aproximado de pi?", "2,14", "3,14", "3,41", "4,13", 1, "Matemáticas", "easy");
        q("¿Cuántos grados suman los ángulos internos de un triángulo?", "90", "120", "180", "360", 2, "Matemáticas", "medium");
        q("¿Cuánto es 7 x 8?", "54", "56", "58", "64", 1, "Matemáticas", "easy");
        q("¿Cuál de estos es un número primo?", "12", "15", "17", "21", 2, "Matemáticas", "medium");
        q("¿Cuántos minutos hay en 3 horas?", "120", "150", "160", "180", 3, "Matemáticas", "easy");

        q("¿Cuál es el idioma más hablado del mundo por hablantes nativos?", "Inglés", "Español", "Chino mandarín", "Hindi", 2, "Cultura", "medium");
        q("¿Cuál es la moneda de Bolivia?", "Boliviano", "Peso", "Sol", "Guaraní", 0, "Cultura", "easy");
        q("¿Cuál es el idioma oficial de Brasil?", "Español", "Inglés", "Portugués", "Francés", 2, "Cultura", "easy");
        q("¿En qué ciudad se celebra el Carnaval declarado Patrimonio de la Humanidad por la UNESCO?", "La Paz", "Oruro", "Potosí", "Tarija", 1, "Cultura", "hard");
        q("¿Cuál es un plato típico boliviano?", "Salteñas", "Paella", "Sushi", "Tacos", 0, "Cultura", "easy");
        q("¿En qué ciudad se celebra la Entrada del Gran Poder?", "Cochabamba", "Sucre", "La Paz", "Santa Cruz", 2, "Cultura", "hard");
        q("¿Cuántos días tiene un año bisiesto?", "365", "366", "364", "367", 1, "Cultura", "easy");
        q("¿Cuál de estos es un idioma originario de Bolivia?", "Latín", "Náhuatl", "Maya", "Aymara", 3, "Cultura", "medium");
    }
}
