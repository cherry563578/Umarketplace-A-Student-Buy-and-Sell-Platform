package umarketplace.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class UsersFileStore {

    private final Path filePath;
    private final List<User> users = new ArrayList<>();
    private final Map<String, User> byEmailOrId = new HashMap<>();
    private final Set<String> registeredKeys = new HashSet<>();

    public UsersFileStore(String filePathStr) {
        this.filePath = Paths.get(filePathStr);
        loadOrSeedUsers();
    }

    public synchronized void loadOrSeedUsers() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }

            if (!Files.exists(filePath) || Files.size(filePath) == 0) {
                seedDefaultUsers();
                persist();
                return;
            }

            List<User> loaded = new ArrayList<>();
            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    User u = User.fromFileLine(line);
                    if (u != null) loaded.add(u);
                }
            }

            if (loaded.isEmpty()) {
                seedDefaultUsers();
                persist();
                return;
            }

            rebuildIndexes(loaded);
        } catch (IOException e) {
            e.printStackTrace();
            seedDefaultUsers();
        }
    }

    private void seedDefaultUsers() {
        rebuildIndexes(new ArrayList<>());

        addInternal(new User("123456", "Marco Santos", "College of Computing Education", "BSIT",
            "m.santos.123456@umindanao.edu.ph", "0917-111-0001", "Marco Santos", "password123"));

        addInternal(new User("123457", "Bianca Reyes", "College of Arts and Sciences Education", "BS Psychology",
            "b.reyes.123457@umindanao.edu.ph", "0917-111-0002", "Bianca Reyes", "password123"));

        addInternal(new User("123458", "Carlo Mendoza", "College of Computing Education", "BSCS",
            "c.mendoza.123458@umindanao.edu.ph", "0917-111-0003", "Carlo Mendoza", "password123"));

        addInternal(new User("123459", "Denise Cruz", "College of Engineering Education", "BSCpE",
            "d.cruz.123459@umindanao.edu.ph", "0917-111-0004", "Denise Cruz", "password123"));

        addInternal(new User("123460", "Ethan Villanueva", "College of Accounting Education", "BSA",
            "e.villanueva.123460@umindanao.edu.ph", "0917-111-0005", "Ethan Villanueva", "password123"));

        addInternal(new User("123461", "Fiona Bautista", "College of Teacher Education", "BSED",
            "f.bautista.123461@umindanao.edu.ph", "0917-111-0006", "Fiona Bautista", "password123"));

        addInternal(new User("123463", "Hannah Aquino", "College of Business Administration Education", "BSBA",
            "h.aquino.123463@umindanao.edu.ph", "0917-111-0008", "Hannah Aquino", "password123"));

        addInternal(new User("123464", "Ivan Ramos", "College of Computing Education", "BSIT",
            "i.ramos.123464@umindanao.edu.ph", "0917-111-0009", "Ivan Ramos", "password123"));
        
        addInternal(new User("123465", "Julia Fernandez", "College of Arts and Sciences Education", "AB Communication",
                "j.fernandez.123465@umindanao.edu.ph", "0917-111-0010", "Julia Fernandez", "password123"));

            addInternal(new User("123466", "Kevin Garcia", "College of Computing Education", "BSIT",
                "k.garcia.123466@umindanao.edu.ph", "0917-111-0011", "Kevin Garcia", "password123"));

            addInternal(new User("123467", "Lara Martinez", "College of Business Administration Education", "BSBA",
                "l.martinez.123467@umindanao.edu.ph", "0917-111-0012", "Lara Martinez", "password123"));

            addInternal(new User("123468", "Miguel Torres", "College of Engineering Education", "BSCE",
                "m.torres.123468@umindanao.edu.ph", "0917-111-0013", "Miguel Torres", "password123"));

            addInternal(new User("123469", "Nicole Flores", "College of Accounting Education", "BSA",
                "n.flores.123469@umindanao.edu.ph", "0917-111-0014", "Nicole Flores", "password123"));

            addInternal(new User("123470", "Oscar Rivera", "College of Computing Education", "BSCS",
                "o.rivera.123470@umindanao.edu.ph", "0917-111-0015", "Oscar Rivera", "password123"));

            addInternal(new User("123471", "Patricia Gonzales", "College of Teacher Education", "BEED",
                "p.gonzales.123471@umindanao.edu.ph", "0917-111-0016", "Patricia Gonzales", "password123"));

            addInternal(new User("123472", "Quentin Herrera", "College of Engineering Education", "BSEE",
                "q.herrera.123472@umindanao.edu.ph", "0917-111-0017", "Quentin Herrera", "password123"));

            addInternal(new User("123473", "Rachel Mendoza", "College of Computing Education", "BSIT",
                "r.mendoza.123473@umindanao.edu.ph", "0917-111-0018", "Rachel Mendoza", "password123"));

            addInternal(new User("123474", "Samuel Castillo", "College of Business Administration Education", "BSBA",
                "s.castillo.123474@umindanao.edu.ph", "0917-111-0019", "Samuel Castillo", "password123"));

            addInternal(new User("123475", "Trisha Navarro", "College of Arts and Sciences Education", "BS Psychology",
                "t.navarro.123475@umindanao.edu.ph", "0917-111-0020", "Trisha Navarro", "password123"));

            addInternal(new User("123476", "Ulysses Ramos", "College of Computing Education", "BSCS",
                "u.ramos.123476@umindanao.edu.ph", "0917-111-0021", "Ulysses Ramos", "password123"));

            addInternal(new User("123477", "Vanessa Aquino", "College of Accounting Education", "BSA",
                "v.aquino.123477@umindanao.edu.ph", "0917-111-0022", "Vanessa Aquino", "password123"));

            addInternal(new User("123478", "William Reyes", "College of Engineering Education", "BSCpE",
                "w.reyes.123478@umindanao.edu.ph", "0917-111-0023", "William Reyes", "password123"));

            addInternal(new User("123479", "Xandra Villanueva", "College of Teacher Education", "BSED",
                "x.villanueva.123479@umindanao.edu.ph", "0917-111-0024", "Xandra Villanueva", "password123"));

            addInternal(new User("123480", "Yohan Cruz", "College of Computing Education", "BSIT",
                "y.cruz.123480@umindanao.edu.ph", "0917-111-0025", "Yohan Cruz", "password123"));

            addInternal(new User("123481", "Zara Bautista", "College of Business Administration Education", "BSBA",
                "z.bautista.123481@umindanao.edu.ph", "0917-111-0026", "Zara Bautista", "password123"));

            addInternal(new User("123482", "Adrian Perez", "College of Engineering Education", "BSME",
                "a.perez.123482@umindanao.edu.ph", "0917-111-0027", "Adrian Perez", "password123"));

            addInternal(new User("123483", "Beatrice Lim", "College of Accounting Education", "BSA",
                "b.lim.123483@umindanao.edu.ph", "0917-111-0028", "Beatrice Lim", "password123"));

            addInternal(new User("123484", "Christian Salazar", "College of Computing Education", "BSCS",
                "c.salazar.123484@umindanao.edu.ph", "0917-111-0029", "Christian Salazar", "password123"));

            addInternal(new User("123485", "Diana Padilla", "College of Arts and Sciences Education", "AB Communication",
                "d.padilla.123485@umindanao.edu.ph", "0917-111-0030", "Diana Padilla", "password123"));

            addInternal(new User("123486", "Elijah Santiago", "College of Engineering Education", "BSCE",
                "e.santiago.123486@umindanao.edu.ph", "0917-111-0031", "Elijah Santiago", "password123"));

            addInternal(new User("123487", "Faith Morales", "College of Computing Education", "BSIT",
                "f.morales.123487@umindanao.edu.ph", "0917-111-0032", "Faith Morales", "password123"));

            addInternal(new User("123488", "Gabriel Dominguez", "College of Business Administration Education", "BSBA",
                "g.dominguez.123488@umindanao.edu.ph", "0917-111-0033", "Gabriel Dominguez", "password123"));

            addInternal(new User("123489", "Hazel Ortega", "College of Teacher Education", "BEED",
                "h.ortega.123489@umindanao.edu.ph", "0917-111-0034", "Hazel Ortega", "password123"));

            addInternal(new User("123490", "Ian Flores", "College of Computing Education", "BSCS",
                "i.flores.123490@umindanao.edu.ph", "0917-111-0035", "Ian Flores", "password123"));

            addInternal(new User("123491", "Jasmine Valdez", "College of Accounting Education", "BSA",
                "j.valdez.123491@umindanao.edu.ph", "0917-111-0036", "Jasmine Valdez", "password123"));

            addInternal(new User("123492", "Kyle Soriano", "College of Engineering Education", "BSEE",
                "k.soriano.123492@umindanao.edu.ph", "0917-111-0037", "Kyle Soriano", "password123"));

            addInternal(new User("123493", "Leah Cabrera", "College of Computing Education", "BSIT",
                "l.cabrera.123493@umindanao.edu.ph", "0917-111-0038", "Leah Cabrera", "password123"));

            addInternal(new User("123494", "Matthew Dela Cruz", "College of Business Administration Education", "BSBA",
                "m.delacruz.123494@umindanao.edu.ph", "0917-111-0039", "Matthew Dela Cruz", "password123"));

            addInternal(new User("123495", "Nadine Pineda", "College of Arts and Sciences Education", "BS Psychology",
                "n.pineda.123495@umindanao.edu.ph", "0917-111-0040", "Nadine Pineda", "password123"));

            addInternal(new User("123496", "Oliver Manalo", "College of Computing Education", "BSCS",
                "o.manalo.123496@umindanao.edu.ph", "0917-111-0041", "Oliver Manalo", "password123"));

            addInternal(new User("123497", "Paula Herrera", "College of Teacher Education", "BSED",
                "p.herrera.123497@umindanao.edu.ph", "0917-111-0042", "Paula Herrera", "password123"));

            addInternal(new User("123498", "Rafael Aquino", "College of Engineering Education", "BSCE",
                "r.aquino.123498@umindanao.edu.ph", "0917-111-0043", "Rafael Aquino", "password123"));

            addInternal(new User("123499", "Samantha Garcia", "College of Computing Education", "BSIT",
                "s.garcia.123499@umindanao.edu.ph", "0917-111-0044", "Samantha Garcia", "password123"));

            addInternal(new User("123500", "Theodore Ramos", "College of Accounting Education", "BSA",
                "t.ramos.123500@umindanao.edu.ph", "0917-111-0045", "Theodore Ramos", "password123"));

            addInternal(new User("123501", "Uma Reyes", "College of Business Administration Education", "BSBA",
                "u.reyes.123501@umindanao.edu.ph", "0917-111-0046", "Uma Reyes", "password123"));

            addInternal(new User("123502", "Victor Mendoza", "College of Engineering Education", "BSME",
                "v.mendoza.123502@umindanao.edu.ph", "0917-111-0047", "Victor Mendoza", "password123"));

            addInternal(new User("123503", "Wendy Castillo", "College of Computing Education", "BSCS",
                "w.castillo.123503@umindanao.edu.ph", "0917-111-0048", "Wendy Castillo", "password123"));

            addInternal(new User("123504", "Xavier Torres", "College of Arts and Sciences Education", "AB Communication",
                "x.torres.123504@umindanao.edu.ph", "0917-111-0049", "Xavier Torres", "password123"));

            addInternal(new User("123505", "Yvonne Flores", "College of Teacher Education", "BEED",
                "y.flores.123505@umindanao.edu.ph", "0917-111-0050", "Yvonne Flores", "password123"));

            addInternal(new User("123506", "Zachary Rivera", "College of Computing Education", "BSIT",
                "z.rivera.123506@umindanao.edu.ph", "0917-111-0051", "Zachary Rivera", "password123"));

            addInternal(new User("123507", "Alyssa Fernandez", "College of Accounting Education", "BSA",
                "a.fernandez.123507@umindanao.edu.ph", "0917-111-0052", "Alyssa Fernandez", "password123"));

            addInternal(new User("123508", "Brandon Martinez", "College of Engineering Education", "BSCpE",
                "b.martinez.123508@umindanao.edu.ph", "0917-111-0053", "Brandon Martinez", "password123"));

            addInternal(new User("123509", "Clarisse Gonzales", "College of Computing Education", "BSCS",
                "c.gonzales.123509@umindanao.edu.ph", "0917-111-0054", "Clarisse Gonzales", "password123"));

            addInternal(new User("123510", "Dominic Perez", "College of Business Administration Education", "BSBA",
                "d.perez.123510@umindanao.edu.ph", "0917-111-0055", "Dominic Perez", "password123"));

            addInternal(new User("123511", "Erika Navarro", "College of Arts and Sciences Education", "BS Psychology",
                "e.navarro.123511@umindanao.edu.ph", "0917-111-0056", "Erika Navarro", "password123"));

            addInternal(new User("123512", "Francis Bautista", "College of Computing Education", "BSIT",
                "f.bautista.123512@umindanao.edu.ph", "0917-111-0057", "Francis Bautista", "password123"));

            addInternal(new User("123513", "Grace Santiago", "College of Teacher Education", "BSED",
                "g.santiago.123513@umindanao.edu.ph", "0917-111-0058", "Grace Santiago", "password123"));

            addInternal(new User("123514", "Henry Lim", "College of Engineering Education", "BSCE",
                "h.lim.123514@umindanao.edu.ph", "0917-111-0059", "Henry Lim", "password123"));
        }

    private void rebuildIndexes(List<User> source) {
        users.clear();
        byEmailOrId.clear();
        registeredKeys.clear();
        for (User u : source) {
            addInternal(u);
        }
    }

    private boolean addInternal(User user) {
        if (user == null) return false;
        String emailKey = norm(user.getEmail());
        String idKey = norm(user.getStudentId());

        if (emailKey.isEmpty() || registeredKeys.contains(emailKey)) return false;
        if (!idKey.isEmpty() && registeredKeys.contains(idKey)) return false;

        users.add(user);
        registeredKeys.add(emailKey);
        byEmailOrId.put(emailKey, user);

        if (!idKey.isEmpty()) {
            registeredKeys.add(idKey);
            byEmailOrId.put(idKey, user);
        }
        return true;
    }

    public synchronized String registerUser(User newUser) {
        if (newUser == null) return "Invalid account details.";
        if (!User.isValidUmindanaoEmail(newUser.getEmail())) {
            return "Registration requires a valid @umindanao.edu.ph email address.";
        }
        if (newUser.getPassword() == null || newUser.getPassword().trim().isEmpty()) {
            return "Please enter a password.";
        }

        String emailKey = norm(newUser.getEmail());
        String idKey = norm(newUser.getStudentId());

        if (registeredKeys.contains(emailKey)) {
            return "An account with this @umindanao.edu.ph email already exists.";
        }
        if (!idKey.isEmpty() && registeredKeys.contains(idKey)) {
            return "This Student ID is already registered.";
        }

        addInternal(newUser);
        persist();
        return null; // null means success
    }

    public synchronized User authenticate(String identifier, String password) {
        if (identifier == null || password == null) return null;
        User found = byEmailOrId.get(norm(identifier));
        if (found != null && found.getPassword().equals(password)) {
            return found;
        }
        return null;
    }

    public synchronized void updateUser(User oldState, User updated) {
        if (updated == null) return;
        if (oldState != null) {
            String oldEmail = norm(oldState.getEmail());
            String oldId = norm(oldState.getStudentId());
            if (!oldEmail.isEmpty()) {
                registeredKeys.remove(oldEmail);
                byEmailOrId.remove(oldEmail);
            }
            if (!oldId.isEmpty()) {
                registeredKeys.remove(oldId);
                byEmailOrId.remove(oldId);
            }
            users.remove(oldState);
        }
        if (!users.contains(updated)) {
            users.add(updated);
        }
        String newEmail = norm(updated.getEmail());
        String newId = norm(updated.getStudentId());
        if (!newEmail.isEmpty()) {
            registeredKeys.add(newEmail);
            byEmailOrId.put(newEmail, updated);
        }
        if (!newId.isEmpty()) {
            registeredKeys.add(newId);
            byEmailOrId.put(newId, updated);
        }
        persist();
    }

    public synchronized void persist() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (User u : users) {
                    writer.write(u.toFileLine());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}