package umarketplace.model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import umarketplace.util.Algorithms;

public class ItemsFileStore {

    private final Path filePath;

    private final List<Items> listings = new ArrayList<>();               
    private final Map<String, Items> byId = new HashMap<>();              
    private final Map<String, List<Items>> byCategory = new HashMap<>();   
    private final Set<String> knownIds = new HashSet<>();                   

    public ItemsFileStore(String filePathStr) {
        this.filePath = Paths.get(filePathStr);
        loadOrSeedListings();    
    }

    // ---------------------------------------------------------------
    // Loading / saving
    // ---------------------------------------------------------------

    public List<Items> loadOrSeedListings() {
        try {
            if (filePath.getParent() != null) Files.createDirectories(filePath.getParent());

            if (!Files.exists(filePath) || Files.size(filePath) == 0) {
                seedSampleListings();
                persist();
                return listings;
            }

            List<Items> read = readListingsFromDisk();
            if (read.isEmpty()) {
                seedSampleListings();
                persist();
                return listings;
            }

            rebuildIndexesFrom(read);
            return listings;

        } catch (IOException e) {
            seedSampleListings();
            return listings;
        }
    }

    public void saveListings(List<Items> ignored) {
        persist();
    }

    private void persist() {
        try {
            if (filePath.getParent() != null) Files.createDirectories(filePath.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (Items item : listings) {
                    writer.write(item.toFileLine());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<Items> readListingsFromDisk() throws IOException {
        List<Items> result = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Items item = Items.fromFileLine(line);
                if (item != null) result.add(item);
            }
        }
        return result;
    }

    private void rebuildIndexesFrom(List<Items> source) {
        listings.clear();
        byId.clear();
        byCategory.clear();
        knownIds.clear();
        for (Items item : source) addInternal(item);
    }

    // ---------------------------------------------------------------
    // Mutations (all maintain indexes)
    // ---------------------------------------------------------------

    public boolean add(Items item) {
        boolean ok = addInternal(item);
        if (ok) persist();
        return ok;
    }

    private boolean addInternal(Items item) {
        if (item == null) return false;
        String id = norm(item.getId());
        if (!id.isEmpty() && !knownIds.add(id)) return false;   // Set rejects duplicate id
        listings.add(item);
        if (!id.isEmpty()) byId.put(id, item);                  // HashMap id index
        byCategory.computeIfAbsent(norm(item.getCategory()), k -> new ArrayList<>()).add(item);
        return true;
    }

    public boolean remove(Items item) {
        if (item == null || !listings.remove(item)) return false;
        String id = norm(item.getId());
        if (!id.isEmpty()) { byId.remove(id); knownIds.remove(id); }
        String cat = norm(item.getCategory());
        List<Items> bucket = byCategory.get(cat);
        if (bucket != null) {
            bucket.remove(item);
            if (bucket.isEmpty()) byCategory.remove(cat);
        }
        persist();
        return true;
    }

    public void removeAll(List<Items> items) {
        if (items == null || items.isEmpty()) return;
        for (Items item : items) {
            listings.remove(item);
            String id = norm(item.getId());
            if (!id.isEmpty()) { byId.remove(id); knownIds.remove(id); }
            String cat = norm(item.getCategory());
            List<Items> bucket = byCategory.get(cat);
            if (bucket != null) bucket.remove(item);
        }
        byCategory.entrySet().removeIf(e -> e.getValue().isEmpty());
        persist();
    }

    public void clear() {
        listings.clear();
        byId.clear();
        byCategory.clear();
        knownIds.clear();
        persist();
    }

    /** Call after mutating an Items instance in place (used by EditItems). */
    public void refreshItem(Items item) {
        if (item == null) return;
        String id = norm(item.getId());
        if (!id.isEmpty()) byId.put(id, item);
        byCategory.values().forEach(b -> b.remove(item));
        byCategory.entrySet().removeIf(e -> e.getValue().isEmpty());
        byCategory.computeIfAbsent(norm(item.getCategory()), k -> new ArrayList<>()).add(item);
        persist();
    }

    // ---------------------------------------------------------------
    // Index-backed reads (HashMap / Set)
    // ---------------------------------------------------------------

    public Items findById(String id)          { return byId.get(norm(id)); }
    public boolean existsId(String id)        { return knownIds.contains(norm(id)); }
    public List<Items> byCategory(String cat) {
        List<Items> b = byCategory.get(norm(cat));
        return b == null ? new ArrayList<>() : new ArrayList<>(b);
    }
    public Set<String> allIds()               { return new HashSet<>(knownIds); }
    public List<Items> all()                  { return listings; }          // live reference
    public boolean isEmpty()                  { return listings.isEmpty(); }
    public int size()                         { return listings.size(); }

    // ---------------------------------------------------------------
    // Algorithms (foundation)
    // ---------------------------------------------------------------

    /** MERGE SORT in place. */
    public void sort(java.util.Comparator<Items> cmp) { Algorithms.mergeSort(listings, cmp); }

    /** LINEAR SEARCH by title. */
    public List<Items> searchByTitle(String query) {
        return Algorithms.linearSearchByTitle(listings, Items::getTitle, query);
    }

    // ---------------------------------------------------------------
    // Seed data
    // ---------------------------------------------------------------

    private void seedSampleListings() {
        listings.clear();
        byId.clear();
        byCategory.clear();
        knownIds.clear();

        addInternal(new Items("L001","Uniforms","PE uniform set","RESERVED",350.0,
            "pe.jpg","Marco Santos","m.santos.123456@umindanao.edu.ph","0917-111-0001",
            "Like New","Complete PE shirt and jogging pants, medium size."));
        addInternal(new Items("L002","School Supplies","Sketchpad","AVAILABLE",100.0,
            "sketchpad.jpg","Bianca Reyes","b.reyes.123457@umindanao.edu.ph","0917-111-0002",
            "Brand New","Spiral drawing pad with thick acid-free sheets."));
        addInternal(new Items("L003","Electronics","ASUS laptop","RESERVED",6500.0,
            "asus.jpg","Carlo Mendoza","c.mendoza.123458@umindanao.edu.ph","0917-111-0003",
            "Good","Runs smoothly for coursework, charger included."));
        addInternal(new Items("L004","Electronics","Ethernet cable","AVAILABLE",250.0,
            "utp.jpg","Denise Cruz","d.cruz.123459@umindanao.edu.ph","0917-111-0004",
            "Like New","Cat6 LAN cable, tested working for lab/dorm setup."));
        addInternal(new Items("L005","Electronics","Sci cal","SOLD",450.0,
            "scical.jpg","Ethan Villanueva","e.villanueva.123460@umindanao.edu.ph","0917-111-0005",
            "Good","Scientific calculator with slide cover, all keys intact."));
        addInternal(new Items("L006","Books","1984","AVAILABLE",220.0,
            "1984.jpg","Fiona Bautista","f.bautista.123461@umindanao.edu.ph","0917-111-0006",
            "Good","1984 by George Orwell"));
        addInternal(new Items("L007","School Supplies","Gel Pen Pack","AVAILABLE",85.0,
            "gel.jpg","Gabriel Navarro","g.navarro.123462@umindanao.edu.ph","0917-111-0007",
            "Brand New","Black 0.5mm pens, pack of 6."));
        addInternal(new Items("L008","Others","UM tumbler","AVAILABLE",300.0,
            "tumbler.jpg","Hannah Aquino","h.aquino.123463@umindanao.edu.ph","0917-111-0008",
            "Like New","Official UM tumbler merch"));
        addInternal(new Items("L009","Electronics","Wireless Mouse","AVAILABLE",380.0,
            "","Ivan Ramos","i.ramos.123464@umindanao.edu.ph","0917-111-0009",
            "Like New","2.4GHz USB receiver included, works for laptop/PC."));
        addInternal(new Items("L010","School Supplies","HBV BallPen","AVAILABLE",60.0,
        	    "hbv-pen.JPG","Julia Fernandez","j.fernandez.123465@umindanao.edu.ph","0917-111-0010",
        	    "Brand New","Set of 12 ballpoint pens for note-taking and communication projects."));
        
        addInternal(new Items("L011","Electronics","SanDisk Flash Drive (64GB)","AVAILABLE",300.0,
        	    "sandisk-usb.jpg","Kevin Garcia","k.garcia.123466@umindanao.edu.ph","0917-111-0011",
        	    "Brand New","64GB USB Type-C flash drive for storing programming files and school projects."));
        
        addInternal(new Items("L012","School Supplies","Accounting Book Volume 2","AVAILABLE",120.0,
        	    "financial-accounting.jpg","Lara Martinez","l.martinez.123467@umindanao.edu.ph","0917-111-0012",
        	    "Good","Accounting reference book covering financial accounting topics and exercises."));
        
        addInternal(new Items("L013","School Supplies","Metric Scale","AVAILABLE",20.0,
        	    "metric-scale.jpg","Miguel Torres","m.torres.123468@umindanao.edu.ph","0917-111-0013",
        	    "Like New","Metric measuring scale useful for engineering drawings and measurements."));
        
        addInternal(new Items("L014","School Supplies","Casio Sci Cal","RESERVED",250.0,
        	    "casio-scientific.jpg","Nicole Flores","n.flores.123469@umindanao.edu.ph","0917-111-0014",
        	    "Like New","Scientific calculator suitable for accounting computations and mathematics."));
        
        addInternal(new Items("L015","Electronics","Melgeek Real81 Keyboard","AVAILABLE",750.0,
        	    "melgeek-keyboard.jpg","Oscar Rivera","o.rivera.123470@umindanao.edu.ph","0917-111-0015",
        	    "Like New","Mechanical keyboard for programming, typing, and computer laboratory activities."));
        
        addInternal(new Items("L016","School Supplies","Cattleya Index Card","AVAILABLE",15.0,
        	    "cattleya-index.jpg","Patricia Gonzales","p.gonzales.123471@umindanao.edu.ph","0917-111-0016",
        	    "Brand New","Index cards for lesson preparation, classroom activities, and student notes."));
        
        addInternal(new Items("L017","School Supplies","Graphing Paper","AVAILABLE",25.0,
        	    "graphing-paper.jpg","Quentin Herrera","q.herrera.123472@umindanao.edu.ph","0917-111-0017",
        	    "Brand New","Graphing paper for engineering calculations, plotting, and technical exercises."));
        
        addInternal(new Items("L018","Electronics","A4tech Mouse","AVAILABLE",100.0,
        	    "a4tech-mouse.jpg","Rachel Mendoza","r.mendoza.123473@umindanao.edu.ph","0917-111-0018",
        	    "Like New","USB computer mouse suitable for programming and everyday computer use."));
        
        addInternal(new Items("L019","School Supplies","Casio AX-120ST","AVAILABLE",150.0,
        	    "casio-ax120st.jpg","Samuel Castillo","s.castillo.123474@umindanao.edu.ph","0917-111-0019",
        	    "Good","Desktop calculator useful for business computations and accounting activities."));
        
        addInternal(new Items("L020","School Supplies","Highlighter Set","AVAILABLE",40.0,
        	    "highlighter-set.jpg","Trisha Navarro","t.navarro.123475@umindanao.edu.ph","0917-111-0020",
        	    "Brand New","Six-color highlighter set for organizing psychology notes and reading materials."));
        
        addInternal(new Items("L021","Electronics","Realme Earphones","AVAILABLE",70.0,
                "realme-earphones.jpg","Ulysses Ramos","u.ramos.123476@umindanao.edu.ph","0917-111-0021",
                "Brand New","Wired earphones suitable for online lectures, coding tutorials, and audio activities."));
        
        addInternal(new Items("L022","School Supplies","NoBrand Sci Cal","RESERVED",100.0,
                "scientific-calculator.jpg","Vanessa Aquino","v.aquino.123477@umindanao.edu.ph","0917-111-0022",
                "Like New","Functional scientific calculator for mathematical and accounting computations."));
        
        addInternal(new Items("L023","School Supplies","Ruler","AVAILABLE",10.0,
                "ruler.jpg","William Reyes","w.reyes.123478@umindanao.edu.ph","0917-111-0023",
                "Good","Straight ruler for technical drawing, measurements, and engineering activities."));
        
        addInternal(new Items("L024","School Supplies","Weekly Plan Sticky Notes","AVAILABLE",25.0,
                "weekly-sticky-notes.jpg","Xandra Villanueva","x.villanueva.123479@umindanao.edu.ph","0917-111-0024",
                "Brand New","Weekly planning sticky notes for organizing lesson schedules and school tasks."));
        
        addInternal(new Items("L025","Electronics","HDMI Cable","AVAILABLE",70.0,
                "hdmi-cable.JPG","Yohan Cruz","y.cruz.123480@umindanao.edu.ph","0917-111-0025",
                "Like New","One-meter HDMI cable for connecting computers to monitors and external displays."));
        
        addInternal(new Items("L026","Others","UM Tote Bag","AVAILABLE",80.0,
                "um-tote-bag.jpg","Zara Bautista","z.bautista.123481@umindanao.edu.ph","0917-111-0026",
                "Good","University tote bag for carrying notebooks, documents, and everyday school essentials."));
        
        addInternal(new Items("L027","School Supplies","Staedtler Pencil","AVAILABLE",10.0,
                "staedtler-pencil.jpg","Adrian Perez","a.perez.123482@umindanao.edu.ph","0917-111-0027",
                "Brand New","Staedtler pencil suitable for engineering sketches, diagrams, and written calculations."));
        
        addInternal(new Items("L028","School Supplies","Daiso Cutting Mat","SOLD",50.0,
                "daiso.jpg","Beatrice Lim","b.lim.123483@umindanao.edu.ph","0917-111-0028",
                "Like New","Perfect for cutting A4 sized paper"));
        
        addInternal(new Items("L029","Electronics","Realme Type-C Charger","AVAILABLE",120.0,
                "realme-charger.jpg","Christian Salazar","c.salazar.123484@umindanao.edu.ph","0917-111-0029",
                "Like New","Type-C charging adapter for compatible devices and everyday campus use."));
        
        addInternal(new Items("L030","School Supplies","No BackPrint Photo Paper","AVAILABLE",75.0,
                "glossy-photo-paper.jpg","Diana Padilla","d.padilla.123485@umindanao.edu.ph","0917-111-0030",
                "Brand New","Waterproof glossy photo paper for communication projects, layouts, and printed presentations."));
        
        addInternal(new Items("L031","School Supplies","Hard Copy Paper(A4)","AVAILABLE",65.0,
                "bond-paper-a4.jpg","Elijah Santiago","e.santiago.123486@umindanao.edu.ph","0917-111-0031",
                "Brand New","A4 bond paper for engineering reports, technical documents, and school submissions."));
        
        addInternal(new Items("L032","Electronics","Apple EarPods (Type-C)","AVAILABLE",400.0,
                "apple-earpods.jpg","Faith Morales","f.morales.123487@umindanao.edu.ph","0917-111-0032",
                "Like New","Type-C wired earphones for listening to programming tutorials and online lectures."));
        
        addInternal(new Items("L033","School Supplies","Stapler","AVAILABLE",25.0,
                "stapler.jpg","Gabriel Dominguez","g.dominguez.123488@umindanao.edu.ph","0917-111-0033",
                "Good","Compact stapler for organizing business reports, documents, and printed assignments."));
        
        addInternal(new Items("L034","School Supplies","Intermediate Paper","AVAILABLE",25.0,
                "intermediate-paper.jpg","Hazel Ortega","h.ortega.123489@umindanao.edu.ph","0917-111-0034",
                "Brand New","Intermediate paper for classroom activities, teaching demonstrations, and written exercises."));
        
        addInternal(new Items("L035","Electronics","Orashare Powerbank","RESERVED",220.0,
                "orashare-powerbank.jpg","Ian Flores","i.flores.123490@umindanao.edu.ph","0917-111-0035",
                "Like New","Portable power bank for charging devices during classes and computer laboratory sessions."));
        
        addInternal(new Items("L036","School Supplies","Foldable Clipboard","AVAILABLE",35.0,
                "pinkclipboard.jpg","Jasmine Valdez","j.valdez.123491@umindanao.edu.ph","0917-111-0036",
                "Good","Foldable clipboard for organizing accounting worksheets and computation papers."));
        
        addInternal(new Items("L037","Electronics","IOS Charger(Lightning)","AVAILABLE",65.0,
                "ios-charger.jpg","Kyle Soriano","k.soriano.123492@umindanao.edu.ph","0917-111-0037",
                "Good","Lightning charger for IOS"));
        
        addInternal(new Items("L038","School Supplies","ENMY Acrylic Marker","AVAILABLE",200.0,
                "enmy-marker.jpg","Leah Cabrera","l.cabrera.123493@umindanao.edu.ph","0917-111-0038",
                "Like New","36 pieces acrylic markers ideal for arts and crafts."));
        
        addInternal(new Items("L039","School Supplies","B&E Correction Tape","AVAILABLE",10.0,
                "correction-tape.jpg","Matthew Dela Cruz","m.delacruz.123494@umindanao.edu.ph","0917-111-0039",
                "Brand New","Correction tape for keeping business worksheets, notes, and written reports neat."));
        
        addInternal(new Items("L040","Books","Jose Rizal Book","AVAILABLE",75.0,
                "rizal-life-works.jpg","Nadine Pineda","n.pineda.123495@umindanao.edu.ph","0917-111-0040",
                "Good","Reference book about the life, writings, and contributions of Jose Rizal."));
        
        addInternal(new Items("L041","School Supplies","Berkeley Sketch Pad","AVAILABLE",130.0,
                "berkeley-sketchpad.jpg","Oliver Manalo","o.manalo.123496@umindanao.edu.ph","0917-111-0041",
                "Like New","Sketchpad for arts."));
        
        addInternal(new Items("L042","School Supplies","Color Index Self Adhesive","AVAILABLE",20.0,
                "color-index.jpg","Paula Herrera","p.herrera.123497@umindanao.edu.ph","0917-111-0042",
                "Brand New","Self-adhesive colored index tabs for organizing lesson plans and teaching materials."));
        
        addInternal(new Items("L043","School Supplies","Scotch Tape","AVAILABLE",15.0,
                "scotch-tape.jpg","Rafael Aquino","r.aquino.123498@umindanao.edu.ph","0917-111-0043",
                "Good","Scotch Tape for stationary and crafts."));
        
       addInternal(new Items("L044","School Supplies","Curly Scissors","AVAILABLE",20.0,
                "curly-scissors.jpg","Samantha Garcia","s.garcia.123499@umindanao.edu.ph","0917-111-0044",
                "Like New","Curly scissors for arts and crafts."));
        
        addInternal(new Items("L045","School Supplies","Crayons","AVAILABLE",25.0,
                "crayons.jpg","Theodore Ramos","t.ramos.123500@umindanao.edu.ph","0917-111-0045",
                "Good","8 pieces crayons for coloring."));
                	
        addInternal(new Items("L046","School Supplies","Hard Copy Paper(Legal)","AVAILABLE",75.0,
                "bond-paper-legal.jpg","Uma Reyes","u.reyes.123501@umindanao.edu.ph","0917-111-0046",
                "Brand New","Legal-size bond paper for business documents, reports, and printed forms."));
        
        addInternal(new Items("L047","School Supplies","Oil Pastels","AVAILABLE",40.0,
                "oil-pastel.jpg","Victor Mendoza","v.mendoza.123502@umindanao.edu.ph","0917-111-0047",
                "Good","Oil Pastel for coloring."));
        
        addInternal(new Items("L048","School Supplies","Canon SciCal","AVAILABLE",300.0,
                "canon-scical.jpg","Wendy Castillo","w.castillo.123503@umindanao.edu.ph","0917-111-0048",
                "Like New","Scientific Calculator for calculations."));
                
        addInternal(new Items("L049","School Supplies","Pilot Permanent Marker","AVAILABLE",25.0,
                "pilot-marker.jpg","Xavier Torres","x.torres.123504@umindanao.edu.ph","0917-111-0049",
                "Brand New","Permanent marker for labeling communication materials and preparing presentation boards."));
        
        addInternal(new Items("L050","School Supplies","Yellow Paper","AVAILABLE",50.0,
                "yellow-paper.jpg","Yvonne Flores","y.flores.123505@umindanao.edu.ph","0917-111-0050",
                "Brand New","Yellow paper for classroom exercises, teaching demonstrations, and learning activities."));
        
        addInternal(new Items("L051","School Supplies","Canson Watercolour Pad","AVAILABLE",140.0,
        	    "canson.jpg","Zachary Rivera","z.rivera.123506@umindanao.edu.ph","0917-111-0051",
        	    "Good","Watercolour pad for arts and crafts."));
        
         addInternal(new Items("L052","School Supplies","Stabilo Highlighters","AVAILABLE",50.0,
        	    "stabilo.jpg","Alyssa Fernandez","a.fernandez.123507@umindanao.edu.ph","0917-111-0052",
        	    "Like New","Highlighters for highlighting texts."));
        	    
         addInternal(new Items("L053","School Supplies","Whiteboard Marker","AVAILABLE",20.0,
        	    "faber.jpg","Brandon Martinez","b.martinez.123508@umindanao.edu.ph","0917-111-0053",
        	    "Brand New","Faber Castell Whiteboard marker for writing on the board."));
        	    
         addInternal(new Items("L054","School Supplies","Staedtler Eraser","AVAILABLE",40.0,
        	    "staedtler-eraser.jpg","Clarisse Gonzales","c.gonzales.123509@umindanao.edu.ph","0917-111-0054",
        	    "Like New","Eraser for erasing."));
        
         addInternal(new Items("L055","Uniforms","PE Uniform Set","AVAILABLE",300.0,
        	    "pe-set.jpg","Dominic Perez","d.perez.123510@umindanao.edu.ph","0917-111-0055",
        	    "Good","PE Uniform Set, with top and pants."));
        
         addInternal(new Items("L056","Uniforms","ID Sling","AVAILABLE",80.0,
        	    "id-sling.jpg","Erika Navarro","e.navarro.123511@umindanao.edu.ph","0917-111-0056",
        	    "Good","ID Sling."));
        	    
         addInternal(new Items("L057","Others","CCE Pin","AVAILABLE",15.0,
        	    "pin.jpg","Francis Bautista","f.bautista.123512@umindanao.edu.ph","0917-111-0057",
        	    "Like New","CCE Pin from Liber Enterprise."));
        	    
         addInternal(new Items("L058","School Supplies","Kanex Stapler","AVAILABLE",25.0,
        	    "kanex.jpg","Grace Santiago","g.santiago.123513@umindanao.edu.ph","0917-111-0058",
        	    "Brand New","HD-45NR Stapler from Kanex."));
        	    
         addInternal(new Items("L059","Others","Laptop Case","AVAILABLE",30.0,
        	    "laptopcase.jpg","Henry Lim","h.lim.123514@umindanao.edu.ph","0917-111-0059",
        	    "Good","Laptop Case for laptop protection."));

    }

    private String norm(String s) { return s == null ? "" : s.trim(); }
}