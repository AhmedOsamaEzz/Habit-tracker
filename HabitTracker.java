import java.util.Scanner;
import java.time.LocalDate; // so we can store the days of the streak 
import java.util.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class HabitTracker {
    private static final String SAVE_FILE_NAME = "habits.txt";

    static class Habit {
        int id;
        String name;
        LocalDate creationDate;
        Set<LocalDate> days = new HashSet<> ();

        Habit(int id, String name, LocalDate creationDate) {
            this.id = id;
            this.name = name;
            this.creationDate = creationDate;
        }
    }

    static class Stats {
        int totalCompletions;
        int last7DayCompletions;
        int last30DayCompletions;
        int currentStreak;
        int longestStreak;
    }

    static class Container {
        Map<Integer, Habit> mp = new LinkedHashMap();
        static int id = 1;

        void addHabit(String name) {
            Habit temp = new Habit(id++, name, LocalDate.now());
            mp.put(id - 1, temp);
        }

        void addHabit(Habit h, int i) {
            mp.put(id, h);
            id = Math.max(id, i + 1);
        }

        Habit getHabit(int id) {
            return mp.get(id);
        }

        void removeHabit(int id) {
            mp.remove(id);
        }
    }

    static void listHabits(Container c) {
        if(c.mp.isEmpty()) {
            System.out.println("No habits yet");
            return;
        }

        for(Map.Entry<Integer, Habit> i : c.mp.entrySet()) {
            System.out.println(" [" + i.getKey() + "] " + i.getValue().name + " (Created " + i.getValue().creationDate + ")");
        }
    }

    // #TODO 
    // set methods 
    // add remove contains size clear
    static int currentStreakEndingToday(Set<LocalDate> days) {
        int streak = 0;
        LocalDate current = LocalDate.now();
        while(days.contains(current)) {
            streak++;
            current = current.minusDays(1);
        }
        return streak;
    }

    static int getLongestStreak(Set<LocalDate> days) {
        if(days.size() == 0) return 0;
        // List<LocalDate> dates = new ArrayList<>(days);

        int mx = 1;
        boolean first = true;
        LocalDate lst = LocalDate.now();
        int len = 1;
        for(LocalDate  now: days) {
            if(first) {
                lst = now;
                first = false;
                continue;
            }
            if(lst.plusDays(1) == now) {
                len++;
            }else {
                len = 1;
            }
            mx = Math.max(mx, len);
            lst = now;
        }
        return mx;
    }

    static int lastNDays(Set<LocalDate> days, int n) {
        LocalDate cur = LocalDate.now();
        int cnt = 0;
        for(int i = 0; i < n; i++) {
            if(days.contains(cur)) cnt++;
            cur = cur.minusDays(1);
        }
        return cnt;
    }

    static Stats computeStats(Habit h) {
        Stats ret = new Stats();
        ret.totalCompletions = h.days.size(); 
        ret.last7DayCompletions = lastNDays(h.days, 7);
        ret.last30DayCompletions = lastNDays(h.days, 30);
        ret.longestStreak = getLongestStreak(h.days);

        int cur = 0;
        for(int i = 1;; i++) {
            if(lastNDays(h.days, i) == i) cur = i;
            else break;
        }

        ret.currentStreak = cur;

        return ret;
    }

    // UI helpers
    static int getInt(Scanner sc) {
        while(true) {
            // System.out.println("Please enter an Integer between 1 and 5");
            String s = sc.nextLine().trim(); // I don't trust the user 
            int ret = 0;
            try {
                ret = Integer.parseInt(s);
            }   catch (NumberFormatException e) { 
                System.out.println("Please enter a valid Integer");
            }
            return ret;
        }
    }

    static LocalDate getDate(Scanner sc) {
        System.out.println("Print date in (yyyy-mm-dd) format or press enter for today");
        String s = sc.nextLine().trim();

        try {
            LocalDate ret = LocalDate.parse(s);
            System.out.println("Successfully parsed");
            return ret;
        }   catch(DateTimeParseException e) {
            System.out.println("Failed to parse, using today's date");
            return LocalDate.now();
        }
    }

    static void save(Container session) throws IOException{
        try(PrintWriter out = new PrintWriter(new FileWriter(SAVE_FILE_NAME))) {
            int n = session.mp.size(); 
            out.println(n);

            for(Habit h : session.mp.values()) { // name, id, creationDate, number of dates, actual dates
                out.println(h.name);
                out.println(h.id);
                out.println(h.creationDate.toString());
                out.println(h.days.size());

                for(LocalDate i : h.days) {
                    out.println(i.toString());
                }
            }   
        }
    }

    static Container load() throws IOException {
        Container session = new Container();
        File f = new File(SAVE_FILE_NAME);
        if(!f.exists()) return session; // no prior session

        try(Scanner sc = new Scanner(f)) {
            String line1 = sc.nextLine().trim();
            if(line1 == null) return session;

            int n = Integer.parseInt(line1);

            for(int i = 0; i < n; i++) {
                String name = sc.nextLine().trim();

                String id_s = sc.nextLine().trim();
                int id = Integer.parseInt(id_s);

                // String creationdate = sc.nextLine().trim();
                LocalDate creationdate = getDate(sc);

                String m_s = sc.nextLine().trim();
                int m = Integer.parseInt(m_s);

                Habit h = new Habit(id, name, creationdate);
                for(int j = 0; j < m; j++) {
                    LocalDate d = getDate(sc);
                    h.days.add(d);
                }
                session.addHabit(h, id);
            }
            return session;
        }
    }

    // Fadel el UI w el persistence, add ui then add persistence
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Habit Tracker");
        Container session;
        try {
            session = load();
        } catch (IOException e) {
            session = new Container();
            System.out.println("Failed to save starting new session");
        }

        while(true) {
            System.out.println("== Habit tracker menu ==");
            System.out.println("== Choose a number ==");
            System.out.println("1) Add new habit");
            System.out.println("2) List habits");
            System.out.println("3) Mark done");
            System.out.println("4) Show stats");
            System.out.println("5) Delete Habit");
            System.out.println("6) Save and exist"); // for now it doesn't save

            int q = getInt(scanner);
            if(q == 1) {
                System.out.println("Enter Habit Name");
                String name;
                name = scanner.nextLine().trim(); // cuz what if name has spaces
                if(name.isEmpty()) {
                    System.out.println("Name can't be empty");
                    continue;
                }
                session.addHabit(name);
                System.out.println("Habit added");

            }else if(q == 2) {
                listHabits(session);

            }else if(q == 3) {
                listHabits(session);
                int id = getInt(scanner);
                Habit h = session.mp.get(id);
                if(h == null) {
                    System.out.println("Habit not found");
                    continue;
                }
                LocalDate d = getDate(scanner);
                h.days.add(d);
                System.out.println("Date marked");
            }else if(q == 4) {
                listHabits(session);
                System.out.println("enter habit id");
                int id = getInt(scanner);
                Habit h = session.getHabit(id);
                if (h == null) {
                    System.out.println("Habit not found.");
                    continue;
                }
                Stats st = computeStats(h);
                System.out.println("Stats for: " + h.name);
                System.out.println("Total completions: " + st.totalCompletions);
                System.out.println("Completions last 7 days: " + st.last7DayCompletions);
                System.out.println("Current streak (ending today): " + st.currentStreak);
                System.out.println("Longest streak: " + st.longestStreak);
            }else if(q == 5) {
                System.out.println("enter habit id");
                int id = getInt(scanner);
                Habit h = session.getHabit(id);
                if(h == null) {
                    System.out.println("Habit not found");
                    continue;
                }
                session.removeHabit(id);
                System.out.println("Habit removed");

            }else if(q == 6) {
                try {
                    save(session);
                    System.out.println("Successfully saved");
                } catch (IOException e) {
                    System.out.println("Failed to save");
                }
                return;
            }
        }
    }
}