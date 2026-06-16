import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AdSystemGUI gui = new AdSystemGUI();
            gui.setVisible(true);
        });
    }
}

class TrieNode {
    Map<Character, TrieNode> children;
    boolean isEndOfWord;
    int frequency;

    public TrieNode() {
        children = new HashMap<>();
        isEndOfWord = false;
        frequency = 0;
    }
}

class Trie {
    private final TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    public void insert(String word) {
        TrieNode current = root;
        for (char ch : word.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }
        current.isEndOfWord = true;
        current.frequency++;
    }

    public boolean contains(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }

    public List<String> getWordsWithPrefix(String prefix, int maxResults) {
        List<String> results = new ArrayList<>();
        if (prefix.isEmpty()) {
            return results;
        }
        TrieNode node = findNode(prefix);
        if (node == null) {
            return results;
        }
        collectWords(node, new StringBuilder(prefix), results, maxResults);
        return results;
    }

    private TrieNode findNode(String prefix) {
        TrieNode current = root;
        for (char ch : prefix.toCharArray()) {
            current = current.children.get(ch);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private void collectWords(TrieNode node, StringBuilder prefix, List<String> results, int maxResults) {
        if (results.size() >= maxResults) {
            return;
        }
        if (node.isEndOfWord) {
            results.add(prefix.toString());
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            prefix.append(entry.getKey());
            collectWords(entry.getValue(), prefix, results, maxResults);
            prefix.deleteCharAt(prefix.length() - 1);
            if (results.size() >= maxResults) {
                return;
            }
        }
    }
}

class SearchHistory {

    private static final int MAX_HISTORY = 10;
    private final LinkedList<String> recentSearches;
    private final Trie searchTrie;

    public SearchHistory() {
        recentSearches = new LinkedList<>();
        searchTrie = new Trie();
    }

    public void addSearch(String query) {
        String normalized = query.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return;
        }
        recentSearches.addLast(normalized);
        if (recentSearches.size() > MAX_HISTORY) {
            recentSearches.removeFirst();
        }
        searchTrie.insert(normalized);
    }

    public List<String> getRecentSearches() {
        return new LinkedList<>(recentSearches);
    }

    public List<String> getSuggestions(String prefix) {
        return searchTrie.getWordsWithPrefix(prefix.trim().toLowerCase(), 5);
    }
}

class UserProfile {

    private final Map<String, Integer> keywordFrequency;

    public UserProfile() {
        keywordFrequency = new HashMap<>();
    }

    public void update(String query) {
        String normalized = query.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return;
        }
        String[] words = normalized.split("\\s+");
        for (String word : words) {
            keywordFrequency.merge(word, 1, Integer::sum);
        }
    }

    public int getFrequency(String keyword) {
        return keywordFrequency.getOrDefault(keyword.toLowerCase(), 0);
    }

    public Map<String, Integer> getAllFrequencies() {
        return keywordFrequency;
    }
}

class Ad {
    private final String title;
    private final String description;
    private final String category;
    private final List<String> keywords;
    private final double baseScore;

    public Ad(String title, String description, String category, List<String> keywords, double baseScore) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.keywords = keywords;
        this.baseScore = baseScore;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public List<String> getKeywords() { return keywords; }
    public double getBaseScore() { return baseScore; }
}

class AdRepository {

    private final List<Ad> ads;

    public AdRepository() {
        ads = new ArrayList<>();
        loadSampleAds();
    }

    public List<Ad> getAllAds() {
        return ads;
    }

    private void loadSampleAds() {
        ads.add(new Ad("UltraBook Pro 15", "Lightweight laptop with 16-hour battery life.",
                "Electronics", List.of("laptop", "computer", "tech", "electronics"), 2.0));
        ads.add(new Ad("SoundWave Headphones", "Noise-cancelling wireless headphones.",
                "Electronics", List.of("headphones", "music", "audio", "electronics"), 1.5));
        ads.add(new Ad("CourtKing Basketball Shoes", "Pro-grade basketball shoes for serious players.",
                "Sports", List.of("basketball", "shoes", "sports", "fitness"), 1.8));
        ads.add(new Ad("TrailBlazer Running Shoes", "Durable shoes for trail and road running.",
                "Sports", List.of("running", "shoes", "fitness", "sports"), 1.6));
        ads.add(new Ad("Gourmet Pizza Deals", "Buy one get one free on large pizzas.",
                "Food", List.of("pizza", "food", "restaurant", "delivery"), 1.2));
        ads.add(new Ad("Fresh Sushi Box", "Daily fresh sushi delivered to your door.",
                "Food", List.of("sushi", "food", "restaurant", "delivery"), 1.3));
        ads.add(new Ad("Skyline Travel Packages", "Discounted flight and hotel bundles.",
                "Travel", List.of("travel", "flight", "hotel", "vacation"), 2.2));
        ads.add(new Ad("Mountain Adventure Tours", "Guided hiking tours in scenic locations.",
                "Travel", List.of("hiking", "travel", "adventure", "outdoors"), 1.7));
        ads.add(new Ad("ProGamer Mechanical Keyboard", "RGB mechanical keyboard built for gamers.",
                "Gaming", List.of("gaming", "keyboard", "computer", "electronics"), 1.9));
        ads.add(new Ad("NextGen Console Bundle", "Latest console with two free games included.",
                "Gaming", List.of("gaming", "console", "games", "electronics"), 2.1));
        ads.add(new Ad("Trendy Streetwear Hoodie", "Comfortable hoodie available in five colors.",
                "Fashion", List.of("fashion", "hoodie", "clothing", "style"), 1.1));
        ads.add(new Ad("Classic Leather Jacket", "Timeless leather jacket for all seasons.",
                "Fashion", List.of("fashion", "jacket", "clothing", "style"), 1.4));
        ads.add(new Ad("Bestseller Novel Collection", "This month's top fiction bestsellers.",
                "Books", List.of("books", "novel", "reading", "fiction"), 1.0));
        ads.add(new Ad("Coding Interview Handbook", "Master data structures and algorithms for interviews.",
                "Books", List.of("books", "coding", "programming", "algorithms"), 1.0));
        ads.add(new Ad("FitTrack Smart Watch", "Track workouts, heart rate, and sleep all day.",
                "Fitness", List.of("fitness", "watch", "health", "electronics"), 1.7));
        ads.add(new Ad("HomeGym Resistance Bands", "Complete resistance band set for home workouts.",
                "Fitness", List.of("fitness", "gym", "workout", "health"), 1.2));
    }
}

class ScoredAd implements Comparable<ScoredAd> {
    private final Ad ad;
    private final double score;

    public ScoredAd(Ad ad, double score) {
        this.ad = ad;
        this.score = score;
    }

    public Ad getAd() { return ad; }
    public double getScore() { return score; }

    @Override
    public int compareTo(ScoredAd other) {
        return Double.compare(other.score, this.score);
    }
}

class AdRanker {

    private static final double KEYWORD_WEIGHT = 0.5;
    private final AdRepository repository;

    public AdRanker(AdRepository repository) {
        this.repository = repository;
    }

    private double computeScore(Ad ad, UserProfile profile) {
        double score = ad.getBaseScore();
        for (String keyword : ad.getKeywords()) {
            score += profile.getFrequency(keyword) * KEYWORD_WEIGHT;
        }
        return score;
    }

    public List<Ad> getTopAds(UserProfile profile, int k) {
        PriorityQueue<ScoredAd> heap = new PriorityQueue<>();
        for (Ad ad : repository.getAllAds()) {
            heap.offer(new ScoredAd(ad, computeScore(ad, profile)));
        }
        List<Ad> topAds = new ArrayList<>();
        int count = Math.min(k, heap.size());
        for (int i = 0; i < count; i++) {
            topAds.add(heap.poll().getAd());
        }
        return topAds;
    }
}

class CategoryColors {
    public static Color get(String category) {
        switch (category) {
            case "Electronics": return new Color(74, 108, 247);
            case "Sports":      return new Color(46, 184, 92);
            case "Food":        return new Color(255, 149, 0);
            case "Travel":      return new Color(0, 172, 193);
            case "Gaming":      return new Color(155, 81, 224);
            case "Fashion":     return new Color(233, 30, 99);
            case "Books":       return new Color(96, 125, 139);
            case "Fitness":     return new Color(244, 67, 54);
            default:            return new Color(120, 120, 120);
        }
    }
}

class AdCardRenderer extends JPanel implements ListCellRenderer<Ad> {

    private final JLabel titleLabel;
    private final JLabel categoryLabel;
    private final JLabel descriptionLabel;
    private final JPanel topRow;

    public AdCardRenderer() {
        setLayout(new BorderLayout(8, 6));
        setBorder(new EmptyBorder(12, 14, 12, 14));

        titleLabel = new JLabel();
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

        categoryLabel = new JLabel();
        categoryLabel.setOpaque(true);
        categoryLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        categoryLabel.setForeground(Color.WHITE);
        categoryLabel.setBorder(new EmptyBorder(3, 10, 3, 10));

        descriptionLabel = new JLabel();
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descriptionLabel.setForeground(new Color(100, 100, 100));

        topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(categoryLabel, BorderLayout.EAST);

        add(topRow, BorderLayout.NORTH);
        add(descriptionLabel, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Ad> list, Ad ad, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        titleLabel.setText(ad.getTitle());
        categoryLabel.setText(ad.getCategory());
        categoryLabel.setBackground(CategoryColors.get(ad.getCategory()));

        int width = Math.max(list.getWidth() - 60, 250);
        descriptionLabel.setText("<html><body style='width:" + width + "px'>" + ad.getDescription() + "</body></html>");

        if (isSelected) {
            setBackground(new Color(230, 240, 255));
        } else {
            setBackground(Color.WHITE);
        }
        setOpaque(true);

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 235, 235)),
                new EmptyBorder(12, 14, 12, 14)));

        return this;
    }
}

class PaddedListCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setBorder(new EmptyBorder(6, 12, 6, 12));
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        if (isSelected) {
            label.setBackground(new Color(230, 240, 255));
        } else {
            label.setBackground(Color.WHITE);
        }
        return label;
    }
}

class AdSystemGUI extends JFrame {

    private static final Color BG_COLOR = new Color(244, 246, 248);
    private static final Color ACCENT_COLOR = new Color(74, 108, 247);

    private final SearchHistory searchHistory;
    private final UserProfile userProfile;
    private final AdRanker adRanker;

    private JTextField searchField;
    private DefaultListModel<String> suggestionModel;
    private JList<String> suggestionList;
    private DefaultListModel<String> historyModel;
    private JList<String> historyList;
    private DefaultListModel<String> interestModel;
    private JList<String> interestList;
    private DefaultListModel<Ad> adModel;
    private JList<Ad> adList;

    public AdSystemGUI() {
        searchHistory = new SearchHistory();
        userProfile = new UserProfile();
        AdRepository adRepository = new AdRepository();
        adRanker = new AdRanker(adRepository);

        setTitle("Smart Ad Recommendation System");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);

        initComponents();
        refreshAds();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        JPanel header = new JPanel();
        header.setBackground(ACCENT_COLOR);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel("Smart Ad Recommendation System");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Ads ranked live based on your search history");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(225, 230, 255));

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitleLabel);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(BG_COLOR);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        add(content, BorderLayout.CENTER);

        JPanel searchArea = new JPanel();
        searchArea.setLayout(new BoxLayout(searchArea, BoxLayout.Y_AXIS));
        searchArea.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchLabel.setBorder(new EmptyBorder(0, 0, 0, 10));

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 215)),
                new EmptyBorder(8, 10, 8, 10)));
        searchField.setToolTipText("Type a search query and press Enter");

        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchButton.setBackground(ACCENT_COLOR);
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setBorder(new EmptyBorder(8, 20, 8, 20));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        suggestionModel = new DefaultListModel<>();
        suggestionList = new JList<>(suggestionModel);
        suggestionList.setCellRenderer(new PaddedListCellRenderer());
        suggestionList.setVisibleRowCount(3);
        suggestionList.setBackground(Color.WHITE);
        JScrollPane suggestionScroll = new JScrollPane(suggestionList);
        suggestionScroll.setBorder(titledBorder("Suggestions"));
        suggestionScroll.setPreferredSize(new Dimension(0, 90));

        searchArea.add(searchPanel);
        searchArea.add(suggestionScroll);
        content.add(searchArea, BorderLayout.NORTH);

        adModel = new DefaultListModel<>();
        adList = new JList<>(adModel);
        adList.setCellRenderer(new AdCardRenderer());
        adList.setBackground(Color.WHITE);
        adList.setFixedCellHeight(-1);
        JScrollPane adScroll = new JScrollPane(adList);
        adScroll.setBorder(titledBorder("Recommended Ads (ranked by relevance)"));
        content.add(adScroll, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setOpaque(false);
        sidePanel.setPreferredSize(new Dimension(280, 0));
        sidePanel.setBorder(new EmptyBorder(0, 16, 0, 0));

        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        historyList.setCellRenderer(new PaddedListCellRenderer());
        historyList.setBackground(Color.WHITE);
        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setBorder(titledBorder("Recent Searches"));

        interestModel = new DefaultListModel<>();
        interestList = new JList<>(interestModel);
        interestList.setCellRenderer(new PaddedListCellRenderer());
        interestList.setBackground(Color.WHITE);
        JScrollPane interestScroll = new JScrollPane(interestList);
        interestScroll.setBorder(titledBorder("Top Interests"));

        sidePanel.add(historyScroll);
        sidePanel.add(Box.createVerticalStrut(16));
        sidePanel.add(interestScroll);
        content.add(sidePanel, BorderLayout.EAST);

        searchButton.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
        });

        suggestionList.addListSelectionListener(e -> {
            String selected = suggestionList.getSelectedValue();
            if (selected != null) {
                searchField.setText(selected);
                searchField.requestFocusInWindow();
            }
        });
    }

    private javax.swing.border.Border titledBorder(String title) {
        javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(225, 225, 230)), title);
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return border;
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) return;

        searchHistory.addSearch(query);
        userProfile.update(query);

        refreshHistory();
        refreshInterests();
        refreshAds();

        searchField.setText("");
        suggestionModel.clear();
    }

    private void updateSuggestions() {
        String text = searchField.getText().trim();
        suggestionModel.clear();
        if (text.isEmpty()) return;
        for (String s : searchHistory.getSuggestions(text)) {
            suggestionModel.addElement(s);
        }
    }

    private void refreshHistory() {
        historyModel.clear();
        List<String> recent = searchHistory.getRecentSearches();
        for (int i = recent.size() - 1; i >= 0; i--) {
            historyModel.addElement(recent.get(i));
        }
    }

    private void refreshInterests() {
        interestModel.clear();
        Map<String, Integer> freq = userProfile.getAllFrequencies();
        freq.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(8)
                .forEach(entry -> interestModel.addElement(entry.getKey() + "  (" + entry.getValue() + ")"));
    }

    private void refreshAds() {
        adModel.clear();
        List<Ad> topAds = adRanker.getTopAds(userProfile, 6);
        for (Ad ad : topAds) {
            adModel.addElement(ad);
        }
    }
}