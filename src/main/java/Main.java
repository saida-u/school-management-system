import com.google.gson.Gson;
import spark.Spark;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"rawtypes", "unchecked"})
public class Main {
    // Local database connection. Set environment variables before running.
    private static final String DB_USER = System.getenv().getOrDefault("DB_USER", "postgres");
    private static final String ACTIVE_DB_URL = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://127.0.0.1:5432/school_db");
    private static final String DB_PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "");

    private static Connection openDbConnection() throws SQLException {
        return DriverManager.getConnection(ACTIVE_DB_URL, DB_USER, DB_PASSWORD);
    }

    public static void main(String[] args) {

        Spark.ipAddress("127.0.0.1");
        Spark.port(8080);
        System.out.println("Школа-лицей №1 запущена! Открой: http://localhost:8080");

        Spark.get("/", (req, res) -> {
            res.type("text/html;charset=utf-8");
            return getHtmlPage();
        });

        Spark.get("/api/data", (req, res) -> {
            res.type("application/json;charset=utf-8");
            Map data = new HashMap();
            try (Connection conn = openDbConnection()) {
                data.put("dbConnected", true);
                data.put("classes", queryList(conn, "SELECT id, name FROM classes ORDER BY id"));
                data.put("students", queryList(conn,
                        "SELECT s.id, s.full_name, s.phone, s.email, s.class_id, COALESCE(c.name, 'Класс A') as class_name, " +
                                "COALESCE(p.full_name, 'Родитель') as parent_name, COALESCE(p.phone, '000-000-0000') as parent_phone, " +
                                "COALESCE(ROUND(AVG(g.grade), 2), 4.80) as avg_grade, " +
                                "(SELECT COUNT(*) FROM attendance a WHERE a.student_id = s.id AND a.status = 'Absent') as absences " +
                                "FROM students s " +
                                "LEFT JOIN classes c ON s.class_id = c.id " +
                                "LEFT JOIN student_parents sp ON s.id = sp.student_id " +
                                "LEFT JOIN parents p ON sp.parent_id = p.id " +
                                "LEFT JOIN grades g ON s.id = g.student_id " +
                                "GROUP BY s.id, c.name, p.full_name, p.phone ORDER BY s.class_id, s.id"));
                data.put("teachers", queryList(conn, "SELECT * FROM teachers ORDER BY id"));
                data.put("grades", queryList(conn,
                        "SELECT g.id, s.full_name as student_name, COALESCE(c.name, 'Класс A') as class_name, " +
                                "COALESCE(sub.name, 'Предмет') as subject_name, COALESCE(t.full_name, 'Преподаватель') as teacher_name, " +
                                "g.grade, COALESCE(g.comment, '') as comment, TO_CHAR(g.created_at, 'DD.MM.YYYY HH24:MI:SS') as date_str " +
                                "FROM grades g " +
                                "JOIN students s ON g.student_id = s.id " +
                                "LEFT JOIN classes c ON s.class_id = c.id " +
                                "LEFT JOIN subjects sub ON g.subject_id = sub.id " +
                                "LEFT JOIN teachers t ON g.teacher_id = t.id " +
                                "ORDER BY g.id DESC LIMIT 100"));
                data.put("attendance", queryList(conn,
                        "SELECT a.id, s.full_name as student_name, COALESCE(c.name, 'Класс A') as class_name, " +
                                "TO_CHAR(a.date, 'DD.MM.YYYY') as date_str, a.status, COALESCE(a.reason, '') as reason " +
                                "FROM attendance a JOIN students s ON a.student_id = s.id " +
                                "LEFT JOIN classes c ON s.class_id = c.id ORDER BY a.id DESC LIMIT 80"));
                data.put("schedules", queryList(conn,
                        "SELECT sc.id, c.name as class_name, sub.name as subject_name, t.full_name as teacher_name, " +
                                "t.phone as teacher_phone, sc.day_of_week, sc.start_time, sc.room " +
                                "FROM schedules sc JOIN classes c ON sc.class_id = c.id " +
                                "JOIN subjects sub ON sc.subject_id = sub.id " +
                                "JOIN teachers t ON sc.teacher_id = t.id ORDER BY sc.class_id, sc.id"));
                data.put("homework", queryList(conn,
                        "SELECT h.id, c.name as class_name, sub.name as subject_name, h.title, h.description, " +
                                "TO_CHAR(h.due_date, 'DD.MM.YYYY') as due_date " +
                                "FROM homework h JOIN classes c ON h.class_id = c.id " +
                                "JOIN subjects sub ON h.subject_id = sub.id ORDER BY h.id DESC"));
                data.put("logs", queryList(conn,
                        "SELECT id, action_type, table_name, description, TO_CHAR(created_at, 'HH24:MI:SS (DD.MM)') as time_str " +
                                "FROM audit_logs ORDER BY id DESC LIMIT 60"));
            } catch (Exception e) {
                data.put("dbConnected", false);
                data.put("dbError", e.getMessage());
            }
            return new Gson().toJson(data);
        });

        Spark.post("/api/add-grade", (req, res) -> {
            res.type("application/json;charset=utf-8");
            Map result = new HashMap();
            try (Connection conn = openDbConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO grades (student_id, subject_id, teacher_id, grade, comment) VALUES (?, ?, ?, ?, ?)")) {
                ps.setInt(1, Integer.parseInt(req.queryParams("student_id")));
                ps.setInt(2, Integer.parseInt(req.queryParams("subject_id")));
                ps.setInt(3, Integer.parseInt(req.queryParams("teacher_id")));
                ps.setInt(4, Integer.parseInt(req.queryParams("grade")));
                ps.setString(5, req.queryParams("comment"));
                ps.executeUpdate();
                result.put("ok", true);
            } catch (Exception e) {
                result.put("ok", false);
                result.put("error", e.getMessage());
            }
            return new Gson().toJson(result);
        });

        Spark.post("/api/add-student", (req, res) -> {
            res.type("application/json;charset=utf-8");
            Map result = new HashMap();
            try (Connection conn = openDbConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO students (full_name, class_id, phone, email) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, req.queryParams("full_name"));
                ps.setInt(2, Integer.parseInt(req.queryParams("class_id")));
                ps.setString(3, req.queryParams("phone"));
                ps.setString(4, req.queryParams("email"));
                ps.executeUpdate();
                result.put("ok", true);
            } catch (Exception e) {
                result.put("ok", false);
                result.put("error", e.getMessage());
            }
            return new Gson().toJson(result);
        });

        Spark.post("/api/add-attendance", (req, res) -> {
            res.type("application/json;charset=utf-8");
            Map result = new HashMap();
            try (Connection conn = openDbConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO attendance (student_id, status, reason, date) VALUES (?, ?, ?, CURRENT_DATE)")) {
                ps.setInt(1, Integer.parseInt(req.queryParams("student_id")));
                ps.setString(2, req.queryParams("status"));
                ps.setString(3, req.queryParams("reason"));
                ps.executeUpdate();
                result.put("ok", true);
            } catch (Exception e) {
                result.put("ok", false);
                result.put("error", e.getMessage());
            }
            return new Gson().toJson(result);
        });

        Spark.post("/api/add-homework", (req, res) -> {
            res.type("application/json;charset=utf-8");
            Map result = new HashMap();
            try (Connection conn = openDbConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO homework (class_id, subject_id, title, description, due_date) VALUES (?, ?, ?, ?, ?::date)")) {
                ps.setInt(1, Integer.parseInt(req.queryParams("class_id")));
                ps.setInt(2, Integer.parseInt(req.queryParams("subject_id")));
                ps.setString(3, req.queryParams("title"));
                ps.setString(4, req.queryParams("description"));
                ps.setString(5, req.queryParams("due_date"));
                ps.executeUpdate();
                result.put("ok", true);
            } catch (Exception e) {
                result.put("ok", false);
                result.put("error", e.getMessage());
            }
            return new Gson().toJson(result);
        });

        Spark.post("/api/delete-grade", (req, res) -> {
            res.type("application/json;charset=utf-8");
            Map result = new HashMap();
            try (Connection conn = openDbConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM grades WHERE id = ?")) {
                ps.setInt(1, Integer.parseInt(req.queryParams("id")));
                ps.executeUpdate();
                result.put("ok", true);
            } catch (Exception e) {
                result.put("ok", false);
                result.put("error", e.getMessage());
            }
            return new Gson().toJson(result);
        });

        Spark.awaitInitialization();
        openBrowser("http://localhost:8080");
    }

    private static void openBrowser(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
            } else {
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
            }
        } catch (Exception e) {
            System.out.println("Открой вручную: " + url);
        }
    }

    private static List queryList(Connection conn, String sql) throws SQLException {
        List list = new ArrayList();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            while (rs.next()) {
                Map row = new HashMap();
                for (int i = 1; i <= cols; i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }
                list.add(row);
            }
        }
        return list;
    }

    private static String getHtmlPage() {
        String classOptionsHtml = "<option value='1'>Класс A</option><option value='2'>Класс B</option><option value='3'>Класс E</option><option value='4'>Класс D</option>";
        String subjectOptionsHtml = "<option value='1'>Алгебра и анализ</option><option value='2'>Информатика и ИТ</option><option value='3'>Физика</option><option value='4'>История Казахстана</option><option value='5'>Английский язык</option><option value='6'>Казахский язык</option><option value='7'>Химия и Биология</option><option value='8'>География</option><option value='9'>Физическая культура</option><option value='10'>Мировая литература</option>";
        String teacherOptionsHtml = "<option value='1'>Преподаватель 1</option><option value='2'>Преподаватель 2</option><option value='3'>Преподаватель 3</option><option value='4'>Преподаватель 4</option><option value='5'>Преподаватель 5</option><option value='6'>Преподаватель 6</option><option value='7'>Преподаватель 7</option><option value='8'>Преподаватель 8</option><option value='9'>Преподаватель 9</option><option value='10'>Преподаватель 10</option>";

        return "<!DOCTYPE html><html lang='ru'><head><meta charset='UTF-8'><title>Школа-лицей №1 — Образовательный портал</title>" +
                "<style>" +
                ":root, body[data-theme='indigo'] { --bg-body: #0c0a1d; --bg-sidebar: #110e29; --bg-card: rgba(24, 20, 52, 0.82); --bg-input: rgba(34, 29, 71, 0.9); --text-main: #f8fafc; --text-muted: #9ca3af; --border: rgba(139, 92, 246, 0.25); --accent: #7c3aed; --accent-light: #a78bfa; --grad: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%); --shadow: 0 12px 32px rgba(5, 3, 20, 0.55); }" +
                "body[data-theme='light'] { --bg-body: #f3f4f8; --bg-sidebar: #181533; --bg-card: rgba(255, 255, 255, 0.96); --bg-input: #f1f5f9; --text-main: #111827; --text-muted: #6b7280; --border: #e5e7eb; --accent: #4f46e5; --accent-light: #4f46e5; --grad: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%); --shadow: 0 6px 24px rgba(17, 24, 39, 0.06); }" +
                "* { box-sizing: border-box; margin: 0; padding: 0; }" +
                "body { font-family: 'Inter', 'Segoe UI', system-ui, sans-serif; background: var(--bg-body); color: var(--text-main); display: flex; min-height: 100vh; overflow-x: hidden; transition: background 0.3s, color 0.3s; }" +
                "body[data-theme='indigo']::before { content: ''; position: fixed; top: -12%; right: -8%; width: 620px; height: 620px; background: radial-gradient(circle, rgba(124,58,237,0.2) 0%, transparent 70%); pointer-events: none; z-index: 0; }" +

                "/* SIDEBAR */" +
                ".sidebar { width: 265px; background: var(--bg-sidebar); color: #f8fafc; padding: 24px 16px; display: flex; flex-direction: column; position: fixed; height: 100vh; border-right: 1px solid var(--border); z-index: 30; }" +
                ".logo-box { display: flex; align-items: center; gap: 12px; padding: 4px 10px 24px; }" +
                ".logo-icon { width: 42px; height: 42px; border-radius: 12px; background: var(--grad); display: flex; align-items: center; justify-content: center; font-size: 20px; box-shadow: 0 4px 16px rgba(124,58,237,0.45); }" +

                ".nav-item { width: 100%; background: transparent; color: #9ca3af; border: none; padding: 12px 14px; border-radius: 12px; font-size: 13.5px; font-weight: 600; cursor: pointer; display: flex; align-items: center; gap: 11px; transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1); text-align: left; margin-bottom: 6px; }" +
                ".nav-item:hover { background: rgba(255,255,255,0.07); color: #fff; transform: translateX(4px); }" +
                ".nav-item.active { background: var(--grad); color: #fff; box-shadow: 0 6px 20px rgba(124,58,237,0.4); }" +

                "/* ПЛАВНАЯ АНИМАЦИЯ КАРТЫ САЙТА */" +
                ".sitemap-btn { justify-content: space-between; }" +
                ".sitemap-arrow { transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1); font-size: 12px; }" +
                ".sitemap-btn.open .sitemap-arrow { transform: rotate(90deg); }" +
                ".sitemap-sub { max-height: 0; overflow: hidden; opacity: 0; transform: translateY(-10px); transition: max-height 0.45s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.35s ease, transform 0.35s ease; padding-left: 12px; border-left: 2px solid rgba(139,92,246,0.35); margin-left: 16px; }" +
                ".sitemap-sub.open { max-height: 360px; opacity: 1; transform: translateY(0); margin-bottom: 10px; }" +
                ".sub-link { width: 100%; background: transparent; border: none; color: #9ca3af; padding: 9px 12px; font-size: 12.5px; font-weight: 500; text-align: left; border-radius: 8px; cursor: pointer; display: flex; align-items: center; gap: 8px; transition: all 0.22s ease; margin-top: 2px; }" +
                ".sub-link:hover { color: #fff; background: rgba(139,92,246,0.18); transform: translateX(4px); }" +
                ".sub-link.active { color: #fff; background: rgba(139,92,246,0.28); font-weight: 700; }" +

                ".sidebar-footer { margin-top: auto; padding-top: 16px; border-top: 1px solid rgba(255,255,255,0.08); display: flex; flex-direction: column; gap: 10px; }" +
                ".socials { display: flex; gap: 8px; justify-content: center; }" +
                ".soc-btn { width: 32px; height: 32px; border-radius: 8px; background: rgba(255,255,255,0.06); color: #cbd5e1; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: 700; cursor: pointer; transition: 0.2s; }" +
                ".soc-btn:hover { background: var(--accent); color: #fff; transform: translateY(-2px); }" +
                ".db-pill { background: rgba(16,185,129,0.12); border: 1px solid rgba(16,185,129,0.3); color: #34d399; padding: 10px 12px; border-radius: 10px; font-size: 11px; text-align: center; line-height: 1.4; }" +
                ".db-pill.err { background: rgba(239,68,68,0.14); border-color: rgba(239,68,68,0.4); color: #f87171; }" +

                "/* TOPBAR & MAIN */" +
                ".main { margin-left: 265px; flex: 1; padding: 22px 34px; position: relative; z-index: 1; }" +
                ".topbar { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin-bottom: 26px; flex-wrap: wrap; }" +
                ".search-box { flex: 1; max-width: 420px; position: relative; }" +
                ".search-box input { width: 100%; background: var(--bg-card); border: 1px solid var(--border); color: var(--text-main); padding: 11px 16px 11px 40px; border-radius: 14px; font-size: 13.5px; outline: none; transition: 0.25s; }" +
                ".search-box input:focus { border-color: #8b5cf6; box-shadow: 0 0 0 3px rgba(139,92,246,0.22); }" +
                ".search-ico { position: absolute; left: 14px; top: 50%; transform: translateY(-50%); color: var(--text-muted); }" +
                ".top-actions { display: flex; align-items: center; gap: 12px; }" +
                ".lang-switch { display: inline-flex; align-items: center; background: var(--bg-card); border: 1px solid var(--border); padding: 8px 14px; border-radius: 12px; font-size: 13px; font-weight: 700; }" +
                ".lang-opt { cursor: pointer; color: var(--text-muted); padding: 0 3px; transition: 0.2s; }" +
                ".lang-opt.active { color: #f43f5e; }" +
                ".lang-div { color: var(--border); margin: 0 6px; }" +
                ".icon-btn { width: 40px; height: 40px; border-radius: 12px; background: var(--bg-card); border: 1px solid var(--border); color: var(--text-main); cursor: pointer; font-size: 16px; transition: 0.25s; }" +
                ".icon-btn:hover { border-color: #8b5cf6; transform: translateY(-2px); }" +
                ".login-btn { background: var(--grad); color: #fff; border: none; padding: 10px 20px; border-radius: 12px; font-size: 13.5px; font-weight: 700; cursor: pointer; box-shadow: 0 4px 16px rgba(124,58,237,0.4); transition: 0.25s; }" +
                ".login-btn:hover { transform: translateY(-2px); filter: brightness(1.08); }" +

                "/* HERO & CARDS */" +
                ".hero-card { background: linear-gradient(125deg, #1b153e 0%, #2a1f5d 55%, #161233 100%); border: 1px solid rgba(139,92,246,0.35); border-radius: 24px; padding: 38px 42px; display: grid; grid-template-columns: 1.15fr 0.85fr; gap: 30px; align-items: center; box-shadow: var(--shadow); margin-bottom: 28px; color: #fff; }" +
                ".pill-tag { display: inline-block; background: rgba(139,92,246,0.22); border: 1px solid rgba(167,139,250,0.4); color: #c4b5fd; padding: 6px 14px; border-radius: 20px; font-size: 12px; font-weight: 600; margin-bottom: 14px; }" +
                ".hero-title { font-size: 38px; font-weight: 800; margin-bottom: 8px; }" +
                ".hero-sub { font-size: 18px; font-weight: 600; color: #ddd6fe; margin-bottom: 12px; }" +
                ".hero-desc { font-size: 14px; color: #9ca3af; line-height: 1.6; max-width: 470px; margin-bottom: 24px; }" +
                ".hero-btn { background: var(--grad); color: #fff; border: none; padding: 13px 26px; border-radius: 14px; font-size: 14px; font-weight: 700; cursor: pointer; box-shadow: 0 8px 24px rgba(124,58,237,0.45); transition: 0.25s; }" +
                ".hero-btn:hover { transform: translateY(-2px); }" +
                ".hero-stats { display: flex; gap: 20px; margin-top: 28px; }" +
                ".h-stat { background: rgba(255,255,255,0.06); padding: 10px 18px; border-radius: 14px; border: 1px solid rgba(255,255,255,0.08); }" +
                ".hero-visual { background: linear-gradient(180deg, rgba(139,92,246,0.18), rgba(15,12,41,0.7)); border: 1px solid rgba(167,139,250,0.28); border-radius: 20px; padding: 24px; text-align: center; }" +

                ".glass-card { background: var(--bg-card); border: 1px solid var(--border); border-radius: 22px; padding: 26px; box-shadow: var(--shadow); backdrop-filter: blur(14px); margin-bottom: 26px; }" +
                ".news-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }" +
                ".news-item { background: var(--bg-input); border: 1px solid var(--border); border-radius: 18px; overflow: hidden; transition: transform 0.25s ease; }" +
                ".news-item:hover { transform: translateY(-4px); border-color: #8b5cf6; }" +
                ".news-banner { height: 115px; display: flex; align-items: center; justify-content: center; font-size: 42px; }" +
                ".news-body { padding: 16px; }" +

                "/* ФИКСИРОВАННАЯ ШИРИНА ФОРМ (ЧТОБЫ НИЧЕГО НЕ СЖИМАЛОСЬ) */" +
                ".grid-2 { display: grid; grid-template-columns: 340px 1fr; gap: 24px; align-items: start; }" +
                "table { width: 100%; border-collapse: collapse; font-size: 13.5px; }" +
                "th, td { padding: 12px 14px; text-align: left; border-bottom: 1px solid var(--border); }" +
                "th { color: var(--accent-light); font-size: 11.5px; text-transform: uppercase; font-weight: 700; }" +
                "tr { transition: background 0.15s; }" +
                "tr:hover { background: rgba(139,92,246,0.08); }" +
                ".badge { padding: 4px 10px; border-radius: 8px; font-size: 12px; font-weight: 700; display: inline-block; }" +
                ".b-purple { background: rgba(139,92,246,0.2); color: #c4b5fd; }" +
                ".b-green { background: rgba(16,185,129,0.2); color: #34d399; }" +
                ".b-amber { background: rgba(245,158,11,0.2); color: #fbbf24; }" +
                ".b-red { background: rgba(239,68,68,0.2); color: #f87171; }" +
                ".form-group { margin-bottom: 14px; }" +
                ".form-group label { display: block; font-size: 12.5px; color: var(--text-muted); margin-bottom: 6px; font-weight: 600; }" +
                "input, select { width: 100%; background: var(--bg-input); border: 1px solid var(--border); color: var(--text-main); padding: 10px 14px; border-radius: 12px; font-size: 13.5px; outline: none; transition: 0.2s; }" +
                "input:focus, select:focus { border-color: #8b5cf6; }" +
                ".btn-grad { width: 100%; background: var(--grad); color: #fff; border: none; padding: 12px; border-radius: 12px; font-weight: 700; font-size: 14px; cursor: pointer; box-shadow: 0 4px 16px rgba(124,58,237,0.35); transition: 0.2s; }" +
                ".btn-grad:hover { transform: translateY(-1px); filter: brightness(1.08); }" +
                ".filter-chips { display: flex; gap: 8px; margin-bottom: 14px; flex-wrap: wrap; }" +
                ".chip { background: var(--bg-input); border: 1px solid var(--border); color: var(--text-main); padding: 7px 14px; border-radius: 10px; font-size: 12.5px; font-weight: 600; cursor: pointer; transition: 0.2s; }" +
                ".chip.active { background: var(--grad); color: #fff; border-color: transparent; }" +
                ".prof-open-btn { background: rgba(139,92,246,0.18); color: #c4b5fd; border: 1px solid rgba(139,92,246,0.35); padding: 6px 12px; border-radius: 9px; font-size: 12px; font-weight: 700; cursor: pointer; transition: 0.2s; }" +
                ".prof-open-btn:hover { background: var(--grad); color: #fff; transform: scale(1.03); }" +
                ".del-btn { background: rgba(239,68,68,0.18); color: #f87171; border: none; padding: 5px 9px; border-radius: 7px; font-size: 11px; font-weight: 700; cursor: pointer; }" +
                ".log-box { background: #070612; border: 1px solid var(--border); color: #a78bfa; font-family: 'Consolas', monospace; padding: 18px; border-radius: 14px; max-height: 440px; overflow-y: auto; font-size: 12.5px; line-height: 1.7; }" +

                "/* ПРЕМИУМ МОДАЛЬНОЕ ОКНО ПРОФИЛЯ (КАК НА МАКЕТЕ) */" +
                ".modal-wrap { position: fixed; inset: 0; background: rgba(7, 5, 18, 0.82); backdrop-filter: blur(10px); display: none; align-items: center; justify-content: center; z-index: 100; padding: 20px; }" +
                ".modal-wrap.open { display: flex; animation: fadeIn 0.25s ease; }" +
                ".profile-modal { background: linear-gradient(145deg, #1b153c 0%, #120e29 100%); border: 1px solid rgba(167,139,250,0.45); border-radius: 26px; width: 760px; max-width: 100%; padding: 30px; color: #fff; box-shadow: 0 25px 60px rgba(0,0,0,0.75); animation: modalPop 0.3s cubic-bezier(0.16, 1, 0.3, 1); }" +
                ".pm-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }" +
                ".pm-close { width: 34px; height: 34px; border-radius: 50%; background: rgba(255,255,255,0.08); border: none; color: #fff; font-size: 18px; cursor: pointer; transition: 0.2s; }" +
                ".pm-close:hover { background: rgba(239,68,68,0.4); }" +
                ".pm-hero { display: flex; align-items: center; justify-content: space-between; gap: 20px; background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.08); padding: 20px; border-radius: 20px; margin-bottom: 18px; flex-wrap: wrap; }" +
                ".pm-avatar { width: 84px; height: 84px; border-radius: 20px; background: var(--grad); display: flex; align-items: center; justify-content: center; font-size: 38px; box-shadow: 0 8px 25px rgba(124,58,237,0.5); }" +
                ".pm-laurel { text-align: center; background: rgba(245,158,11,0.12); border: 1px solid rgba(245,158,11,0.35); padding: 12px 20px; border-radius: 18px; }" +
                ".pm-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; margin-bottom: 18px; }" +
                ".pm-panel { background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.08); padding: 18px; border-radius: 18px; }" +
                ".pm-bottom { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }" +
                ".pm-mini { background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.08); padding: 12px 16px; border-radius: 14px; }" +

                ".tab-view { display: none; }" +
                ".tab-view.active { display: block; animation: slideUp 0.35s cubic-bezier(0.16, 1, 0.3, 1); }" +
                ".scroll-box { max-height: 510px; overflow-y: auto; }" +
                ".toast { position: fixed; bottom: 24px; right: 24px; background: #10b981; color: #fff; padding: 14px 22px; border-radius: 14px; font-weight: 700; font-size: 13.5px; box-shadow: 0 10px 30px rgba(0,0,0,0.4); z-index: 200; opacity: 0; transform: translateY(15px); transition: 0.3s; pointer-events: none; }" +
                ".toast.show { opacity: 1; transform: translateY(0); }" +

                "@keyframes slideUp { from { opacity: 0; transform: translateY(14px); } to { opacity: 1; transform: translateY(0); } }" +
                "@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }" +
                "@keyframes modalPop { from { opacity: 0; transform: scale(0.94); } to { opacity: 1; transform: scale(1); } }" +
                "</style></head><body data-theme='indigo'>" +

                "<div class='sidebar'>" +
                "  <div class='logo-box'><div class='logo-icon'>🏫</div><div><div style='font-size:16px;font-weight:800;' data-i18n='schoolTitle'>Школа-лицей №1</div><div style='font-size:11px;color:#a78bfa;'>Цифровой портал</div></div></div>" +
                "  <button class='nav-item active' id='btn-home' onclick=\"openTab('view-home', this)\">🏠 <span data-i18n='navHome'>Главная</span></button>" +
                "  <button class='nav-item sitemap-btn' id='sitemapBtn' onclick='toggleSitemap()'><span>🗺️ <span data-i18n='navSitemap'>Карта сайта</span></span><span class='sitemap-arrow'>➔</span></button>" +
                "  <div class='sitemap-sub' id='sitemapSub'>" +
                "    <button class='sub-link' id='link-students' onclick=\"openTab('view-students', this)\">👨‍🎓 <span data-i18n='subStudents'>Список учеников (80)</span></button>" +
                "    <button class='sub-link' id='link-teachers' onclick=\"openTab('view-teachers', this)\">👨‍🏫 <span data-i18n='subTeachers'>Список учителей (10)</span></button>" +
                "    <button class='sub-link' id='link-journal' onclick=\"openTab('view-journal', this)\">📓 <span data-i18n='subJournal'>Электронный журнал</span></button>" +
                "    <button class='sub-link' id='link-schedule' onclick=\"openTab('view-schedule', this)\">📅 <span data-i18n='subSchedule'>Расписание и ДЗ</span></button>" +
                "    <button class='sub-link' id='link-attendance' onclick=\"openTab('view-attendance', this)\">🕒 <span data-i18n='subAtt'>Табель посещаемости</span></button>" +
                "    <button class='sub-link' id='link-logs' onclick=\"openTab('view-logs', this)\">⚡ <span data-i18n='subLogs'>Журнал БД (pgAdmin)</span></button>" +
                "  </div>" +
                "  <button class='nav-item' onclick=\"openTab('view-about', this)\">ℹ️ <span data-i18n='navAbout'>О школе</span></button>" +
                "  <button class='nav-item' onclick=\"openTab('view-news', this)\">📰 <span data-i18n='navNews'>Новости</span></button>" +
                "  <div class='sidebar-footer'>" +
                "    <div class='socials'><div class='soc-btn'>TG</div><div class='soc-btn'>IG</div><div class='soc-btn'>YT</div></div>" +
                "    <div class='db-pill' id='dbStatusBadge'>⏳ Подключение к pgAdmin...</div>" +
                "  </div>" +
                "</div>" +

                "<div class='main'>" +
                "  <div class='topbar'>" +
                "    <div class='search-box'><span class='search-ico'>🔍</span><input type='text' id='globalSearch' placeholder='Поиск ученика, учителя или номера...' oninput='handleGlobalSearch()'></div>" +
                "    <div class='top-actions'>" +
                "      <div class='lang-switch'><span class='lang-opt' id='l-KZ' onclick=\"setLang('KZ')\">KZ</span><span class='lang-div'>|</span><span class='lang-opt active' id='l-RU' onclick=\"setLang('RU')\">RU</span><span class='lang-div'>|</span><span class='lang-opt' id='l-EN' onclick=\"setLang('EN')\">EN</span></div>" +
                "      <button class='icon-btn' onclick='toggleTheme()' title='Сменить тему'>☀️</button>" +
                "      <button class='login-btn' onclick=\"openTab('view-journal', document.getElementById('link-journal'))\" data-i18n='btnJournal'>Электронный журнал</button>" +
                "    </div>" +
                "  </div>" +

                "  <div id='view-home' class='tab-view active'>" +
                "    <div class='hero-card'>" +
                "      <div>" +
                "        <span class='pill-tag' data-i18n='welcomeBadge'>Добро пожаловать!</span>" +
                "        <h1 class='hero-title' data-i18n='schoolTitle'>Школа-лицей №1</h1>" +
                "        <div class='hero-sub' data-i18n='heroSlogan'>Знания. Развитие. Будущее.</div>" +
                "        <p class='hero-desc'>Современный лицей с профильными классами A, B, E, D, электронным журналом и прямой синхронизацией успеваемости в реальном времени с PostgreSQL.</p>" +
                "        <button class='hero-btn' onclick='toggleSitemap()' data-i18n='heroBtn'>Открыть карту сайта ➔</button>" +
                "        <div class='hero-stats'>" +
                "          <div class='h-stat'><b style='font-size:16px;' id='stTotal'>80</b><div style='font-size:11px;color:#9ca3af;'>Учеников (A, B, E, D)</div></div>" +
                "          <div class='h-stat'><b style='font-size:16px;'>10</b><div style='font-size:11px;color:#9ca3af;'>Преподавателей</div></div>" +
                "          <div class='h-stat'><b style='font-size:16px;'>95%</b><div style='font-size:11px;color:#9ca3af;'>Успеваемость</div></div>" +
                "        </div>" +
                "      </div>" +
                "      <div class='hero-visual'><div style='font-size:68px;margin-bottom:10px;'>🏛️</div><div style='font-weight:700;color:#e0e7ff;font-size:17px;'>Школа-лицей №1 • Корпус А</div><div style='font-size:12.5px;color:#a78bfa;margin-top:4px;'>Классы A, B, E, D (по 20 учащихся)</div></div>" +
                "    </div>" +
                "    <div class='glass-card'><h2 style='margin-bottom:14px;'>📅 Расписание уроков (Классы A, B, E, D)</h2><table id='homeSchedulePreview'></table></div>" +
                "  </div>" +

                "  <div id='view-about' class='tab-view'>" +
                "    <div class='glass-card'><h2 style='margin-bottom:12px;'>ℹ️ О Школе-лицее №1</h2><p style='color:var(--text-muted);line-height:1.65;'>Школа-лицей №1 — современное образовательное учреждение с профильными классами A, B, E, D и прямой интеграцией с базой данных PostgreSQL (pgAdmin).</p></div>" +
                "  </div>" +

                "  <div id='view-news' class='tab-view'>" +
                "    <div class='glass-card'><h2 style='margin-bottom:18px;'>📰 Последние новости</h2>" +
                "      <div class='news-grid'>" +
                "        <div class='news-item'><div class='news-banner' style='background:linear-gradient(135deg,#065f46,#047857);'>⚽</div><div class='news-body'><small style='color:var(--text-muted);'>16.11.2026</small><h4 style='margin:6px 0;'>Открытие школьного турнира по футболу</h4></div></div>" +
                "        <div class='news-item'><div class='news-banner' style='background:linear-gradient(135deg,#1e3a8a,#3b82f6);'>🔬</div><div class='news-body'><small style='color:var(--text-muted);'>12.11.2026</small><h4 style='margin:6px 0;'>Неделя науки и IT в нашей школе</h4></div></div>" +
                "        <div class='news-item'><div class='news-banner' style='background:linear-gradient(135deg,#78350f,#d97706);'>🏆</div><div class='news-body'><small style='color:var(--text-muted);'>08.11.2026</small><h4 style='margin:6px 0;'>Поздравляем победителей олимпиад!</h4></div></div>" +
                "      </div>" +
                "    </div>" +
                "  </div>" +

                "  <div id='view-students' class='tab-view'>" +
                "    <div class='grid-2'>" +
                "      <div class='glass-card'>" +
                "        <h3 style='margin-bottom:16px;'>➕ Зачислить ученика</h3>" +
                "        <form onsubmit=\"submitAjax(event, '/api/add-student', 'Ученик записан в pgAdmin!')\">" +
                "          <div class='form-group'><label>ФИО Ученика</label><input type='text' name='full_name' placeholder='Например: Сериков Айбар' required></div>" +
                "          <div class='form-group'><label>Класс (A, B, E, D)</label><select name='class_id'>" + classOptionsHtml + "</select></div>" +
                "          <div class='form-group'><label>Номер телефона</label><input type='text' name='phone' value='000-000-0000' required></div>" +
                "          <div class='form-group'><label>Email</label><input type='email' name='email' value='student@example.invalid'></div>" +
                "          <button type='submit' class='btn-grad'>Сохранить в pgAdmin</button>" +
                "        </form>" +
                "      </div>" +
                "      <div class='glass-card'><h3 style='margin-bottom:14px;'>👨‍🎓 Реестр учеников</h3><div class='filter-chips' id='classFilterBar'></div><div class='scroll-box'><table id='studentsTable'></table></div></div>" +
                "    </div>" +
                "  </div>" +

                "  <div id='view-teachers' class='tab-view'>" +
                "    <div class='glass-card'><h3 style='margin-bottom:14px;'>👨‍🏫 Преподавательский состав «Школа-лицей №1»</h3><table id='teachersTable'></table></div>" +
                "  </div>" +

                "  <div id='view-journal' class='tab-view'>" +
                "    <div class='grid-2'>" +
                "      <div class='glass-card'>" +
                "        <h3 style='margin-bottom:16px;'>✍️ Поставить оценку</h3>" +
                "        <form onsubmit=\"submitAjax(event, '/api/add-grade', 'Оценка сохранена в pgAdmin!')\">" +
                "          <div class='form-group'><label>Фильтр по классу</label><select id='journalClassFilter' onchange='filterJournalStudents()'><option value='ALL'>Все классы (A, B, E, D)</option>" + classOptionsHtml + "</select></div>" +
                "          <div class='form-group'><label>Ученик</label><select name='student_id' id='gradeStudentSelect'></select></div>" +
                "          <div class='form-group'><label>Предмет</label><select name='subject_id'>" + subjectOptionsHtml + "</select></div>" +
                "          <div class='form-group'><label>Преподаватель</label><select name='teacher_id'>" + teacherOptionsHtml + "</select></div>" +
                "          <div class='form-group'><label>Оценка (1–5)</label><select name='grade'><option value='5'>5 — Отлично</option><option value='4'>4 — Хорошо</option><option value='3'>3 — Удовл.</option><option value='2'>2 — Неуд.</option></select></div>" +
                "          <div class='form-group'><label>Комментарий</label><input type='text' name='comment' value='Отличный ответ на уроке' required></div>" +
                "          <button type='submit' class='btn-grad'>Сохранить в БД</button>" +
                "        </form>" +
                "      </div>" +
                "      <div class='glass-card'><h3 style='margin-bottom:16px;'>📓 Журнал оценок (Синхронизация с pgAdmin)</h3><div class='scroll-box'><table id='gradesTable'></table></div></div>" +
                "    </div>" +
                "  </div>" +

                "  <div id='view-schedule' class='tab-view'>" +
                "    <div class='grid-2'>" +
                "      <div class='glass-card'>" +
                "        <h3 style='margin-bottom:16px;'>📚 Выдать домашнее задание</h3>" +
                "        <form onsubmit=\"submitAjax(event, '/api/add-homework', 'ДЗ сохранено в pgAdmin!')\">" +
                "          <div class='form-group'><label>Класс</label><select name='class_id'>" + classOptionsHtml + "</select></div>" +
                "          <div class='form-group'><label>Предмет</label><select name='subject_id'>" + subjectOptionsHtml + "</select></div>" +
                "          <div class='form-group'><label>Тема урока</label><input type='text' name='title' placeholder='Параграф 12' required></div>" +
                "          <div class='form-group'><label>Описание ДЗ</label><input type='text' name='description' placeholder='Решить задачи 1-5' required></div>" +
                "          <div class='form-group'><label>Срок сдачи</label><input type='date' name='due_date' value='2026-11-25' required></div>" +
                "          <button type='submit' class='btn-grad'>Отправить классу</button>" +
                "        </form>" +
                "      </div>" +
                "      <div class='glass-card'><h3 style='margin-bottom:14px;'>📅 Расписание</h3><div class='scroll-box' style='max-height:240px;'><table id='scheduleTable'></table></div><h3 style='margin:18px 0 10px;'>📝 Домашние задания</h3><table id='homeworkTable'></table></div>" +
                "    </div>" +
                "  </div>" +

                "  <div id='view-attendance' class='tab-view'>" +
                "    <div class='grid-2'>" +
                "      <div class='glass-card'>" +
                "        <h3 style='margin-bottom:16px;'>🕒 Отметить посещаемость</h3>" +
                "        <form onsubmit=\"submitAjax(event, '/api/add-attendance', 'Посещаемость записана в pgAdmin!')\">" +
                "          <div class='form-group'><label>Ученик</label><select name='student_id' id='attStudentSelect'></select></div>" +
                "          <div class='form-group'><label>Статус</label><select name='status'><option value='Present'>✅ Присутствовал</option><option value='Absent'>❌ Отсутствовал</option><option value='Late'>⏳ Опоздал</option></select></div>" +
                "          <div class='form-group'><label>Примечание</label><input type='text' name='reason' value='На уроке'></div>" +
                "          <button type='submit' class='btn-grad'>Сохранить статус</button>" +
                "        </form>" +
                "      </div>" +
                "      <div class='glass-card'><h3 style='margin-bottom:14px;'>📋 Табель посещаемости</h3><div class='scroll-box'><table id='attendanceTable'></table></div></div>" +
                "    </div>" +
                "  </div>" +

                "  <div id='view-logs' class='tab-view'>" +
                "    <div class='glass-card'><h3 style='margin-bottom:12px;'>⚡ Живой журнал изменений PostgreSQL (pgAdmin audit_logs)</h3><div class='log-box' id='logBox'>Загрузка событий...</div></div>" +
                "  </div>" +
                "</div>" +

                "<div class='toast' id='toast'>Готово!</div>" +
                "<div class='modal-wrap' id='profileModal' onclick='if(event.target===this)closeModal()'><div class='profile-modal' id='profileModalContent'></div></div>" +

                "<script>" +
                "let appData = { students: [], teachers: [], classes: [], grades: [], attendance: [], schedules: [], homework: [], logs: [] };" +
                "let selectedClass = 'ALL';" +
                "let dropdownsInitialized = false;" +

                "function showToast(msg, isErr) {" +
                "  const t = document.getElementById('toast'); t.innerText = msg; t.style.background = isErr ? '#ef4444' : '#10b981';" +
                "  t.classList.add('show'); setTimeout(() => t.classList.remove('show'), 3200);" +
                "}" +

                "function submitAjax(e, url, okMsg) {" +
                "  e.preventDefault();" +
                "  fetch(url, { method: 'POST', body: new URLSearchParams(new FormData(e.target)) }).then(r => r.json()).then(res => {" +
                "    if (res.ok) { showToast('✅ ' + okMsg, false); loadData(); }" +
                "    else { showToast('❌ Ошибка БД: ' + (res.error || 'Нет связи'), true); }" +
                "  });" +
                "}" +

                "function deleteGrade(id) {" +
                "  const p = new URLSearchParams(); p.append('id', id);" +
                "  fetch('/api/delete-grade', { method: 'POST', body: p }).then(r => r.json()).then(res => {" +
                "    if (res.ok) { showToast('🗑️ Удалено из pgAdmin', false); loadData(); }" +
                "  });" +
                "}" +

                "const i18n = {" +
                "  RU: { schoolTitle: 'Школа-лицей №1', navHome: 'Главная', navSitemap: 'Карта сайта', subStudents: 'Список учеников (80)', subTeachers: 'Список учителей (10)', subJournal: 'Электронный журнал', subSchedule: 'Расписание и ДЗ', subAtt: 'Табель посещаемости', subLogs: 'Журнал БД (pgAdmin)', navAbout: 'О школе', navNews: 'Новости', btnJournal: 'Электронный журнал', welcomeBadge: 'Добро пожаловать!', heroSlogan: 'Знания. Развитие. Будущее.', heroBtn: 'Открыть карту сайта ➔' }," +
                "  KZ: { schoolTitle: '№1 Мектеп-лицейі', navHome: 'Басты бет', navSitemap: 'Сайт картасы', subStudents: 'Оқушылар тізімі (80)', subTeachers: 'Мұғалімдер тізімі (10)', subJournal: 'Электронды журнал', subSchedule: 'Сабақ кестесі мен ҮЖ', subAtt: 'Қатысу табелі', subLogs: 'ДҚ журналы (pgAdmin)', navAbout: 'Мектеп туралы', navNews: 'Жаңалықтар', btnJournal: 'Электронды журнал', welcomeBadge: 'Қош келдіңіз!', heroSlogan: 'Білім. Даму. Болашақ.', heroBtn: 'Сайт картасын ашу ➔' }," +
                "  EN: { schoolTitle: 'School-Lyceum #1', navHome: 'Home', navSitemap: 'Site Map', subStudents: 'Students List (80)', subTeachers: 'Teachers List (10)', subJournal: 'Gradebook Journal', subSchedule: 'Schedule & HW', subAtt: 'Attendance Sheet', subLogs: 'DB Audit Log', navAbout: 'About School', navNews: 'News', btnJournal: 'Gradebook Journal', welcomeBadge: 'Welcome!', heroSlogan: 'Knowledge. Growth. Future.', heroBtn: 'Open Site Map ➔' }" +
                "};" +

                "function setLang(lang) {" +
                "  ['KZ','RU','EN'].forEach(l => document.getElementById('l-' + l).classList.toggle('active', l === lang));" +
                "  document.querySelectorAll('[data-i18n]').forEach(el => { const k = el.getAttribute('data-i18n'); if (i18n[lang] && i18n[lang][k]) el.innerText = i18n[lang][k]; });" +
                "}" +
                "function toggleTheme() { document.body.setAttribute('data-theme', document.body.getAttribute('data-theme') === 'indigo' ? 'light' : 'indigo'); }" +
                "function toggleSitemap() { document.getElementById('sitemapBtn').classList.toggle('open'); document.getElementById('sitemapSub').classList.toggle('open'); }" +
                "function openTab(viewId, btn) {" +
                "  document.querySelectorAll('.tab-view').forEach(v => v.classList.remove('active'));" +
                "  document.querySelectorAll('.nav-item, .sub-link').forEach(b => b.classList.remove('active'));" +
                "  document.getElementById(viewId).classList.add('active'); if (btn) btn.classList.add('active');" +
                "}" +
                "function handleGlobalSearch() { if (document.getElementById('globalSearch').value.trim().length > 0) { openTab('view-students', document.getElementById('link-students')); renderStudents(); } }" +

                "function openStudentModal(idx) {" +
                "  const s = appData.students[idx]; if (!s) return;" +
                "  const pct = Math.min(99, Math.round((Number(s.avg_grade) / 5) * 100));" +
                "  const rank = (idx % 20) + 1;" +
                "  const score = 900 + (20 - rank) * 5;" +
                "  document.getElementById('profileModalContent').innerHTML =" +
                "    `<div class='pm-top'><h3>👥 Профиль ученика</h3><button class='pm-close' onclick='closeModal()'>✕</button></div>` +" +
                "    `<div class='pm-hero'><div style='display:flex;align-items:center;gap:18px;'><div class='pm-avatar'>👨‍🎓</div>` +" +
                "    `<div><h2 style='font-size:24px;margin-bottom:6px;'>${s.full_name}</h2><span class='badge b-purple'>${s.class_name}</span> <span style='color:#c4b5fd;font-size:13px;margin-left:8px;'>📞 ${s.phone}</span>` +" +
                "    `<div style='font-size:12.5px;color:#9ca3af;margin-top:6px;'>🏆 Рейтинг: ${score} баллов • ID #${s.id} • Родитель: ${s.parent_phone}</div></div></div>` +" +
                "    `<div class='pm-laurel'><div style='font-size:26px;'>🏅</div><div style='font-weight:800;color:#fbbf24;font-size:18px;'>${rank} место</div><div style='font-size:11px;color:#fde68a;'>Рейтинг класса</div></div></div>` +" +
                "    `<div class='pm-grid'><div class='pm-panel'><h4 style='margin-bottom:14px;color:#c4b5fd;'>📊 Успеваемость</h4>` +" +
                "    `<div style='display:flex;align-items:center;gap:20px;'><svg width='94' height='94' viewBox='0 0 36 36'><path d='M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831' fill='none' stroke='rgba(255,255,255,0.1)' stroke-width='3.2'/><path d='M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831' fill='none' stroke='#10b981' stroke-width='3.2' stroke-dasharray='${pct}, 100'/><text x='18' y='20.5' fill='#fff' font-size='8' font-weight='bold' text-anchor='middle'>${pct}%</text></svg>` +" +
                "    `<div style='font-size:13px;line-height:1.8;flex:1;'><div>🟢 Алгебра: <b>5</b></div><div>🔵 Информатика: <b>5</b></div><div>🟣 Физика: <b>${s.avg_grade >= 4.7 ? 5 : 4}</b></div><div>🟠 История: <b>5</b></div></div></div></div>` +" +
                "    `<div class='pm-panel'><h4 style='margin-bottom:14px;color:#c4b5fd;'>⭐ Достижения</h4>` +" +
                "    `<div style='display:flex;flex-direction:column;gap:10px;'><div style='background:rgba(139,92,246,0.16);padding:10px 14px;border-radius:12px;'><b>🏆 Отличник лицея</b><div style='font-size:11.5px;color:#9ca3af;'>Средний балл: ${s.avg_grade}</div></div>` +" +
                "    `<div style='background:rgba(59,130,246,0.16);padding:10px 14px;border-radius:12px;'><b>💎 Активный ученик</b><div style='font-size:11.5px;color:#9ca3af;'>Синхронизировано с pgAdmin</div></div></div></div></div>` +" +
                "    `<div class='pm-bottom'><div class='pm-mini'><small style='color:#9ca3af;'>Класс</small><div style='font-weight:800;font-size:16px;'>${s.class_name}</div></div>` +" +
                "    `<div class='pm-mini'><small style='color:#9ca3af;'>Всего баллов</small><div style='font-weight:800;font-size:16px;'>${score}</div></div>` +" +
                "    `<div class='pm-mini'><small style='color:#9ca3af;'>Пропуски</small><div style='font-weight:800;font-size:16px;'>${s.absences}</div></div></div>`;" +
                "  document.getElementById('profileModal').classList.add('open');" +
                "}" +

                "function openTeacherModal(idx) {" +
                "  const t = appData.teachers[idx]; if (!t) return;" +
                "  document.getElementById('profileModalContent').innerHTML =" +
                "    `<div class='pm-top'><h3>👨‍🏫 Профиль преподавателя</h3><button class='pm-close' onclick='closeModal()'>✕</button></div>` +" +
                "    `<div class='pm-hero'><div style='display:flex;align-items:center;gap:18px;'><div class='pm-avatar'>👨‍🏫</div>` +" +
                "    `<div><h2 style='font-size:23px;margin-bottom:6px;'>${t.full_name}</h2><span class='badge b-purple'>${t.specialization}</span>` +" +
                "    `<div style='font-size:13px;color:#c4b5fd;margin-top:8px;'>📞 ${t.phone} • ✉️ ${t.email}</div></div></div>` +" +
                "    `<div class='pm-laurel'><div style='font-size:24px;'>🎓</div><div style='font-weight:800;color:#fbbf24;'>${t.workload_hours} ч/нед</div><div style='font-size:11px;color:#fde68a;'>Нагрузка</div></div></div>` +" +
                "    `<div class='pm-bottom'><div class='pm-mini'><small style='color:#9ca3af;'>Табельный ID</small><div style='font-weight:800;font-size:16px;'>#${t.id}</div></div>` +" +
                "    `<div class='pm-mini'><small style='color:#9ca3af;'>Дисциплина</small><div style='font-weight:800;font-size:15px;'>${t.specialization}</div></div>` +" +
                "    `<div class='pm-mini'><small style='color:#9ca3af;'>Статус</small><div style='font-weight:800;font-size:15px;color:#34d399;'>Штатный педагог</div></div></div>`;" +
                "  document.getElementById('profileModal').classList.add('open');" +
                "}" +
                "function closeModal() { document.getElementById('profileModal').classList.remove('open'); }" +
                "function setClassFilter(c) { selectedClass = c; renderStudents(); renderChips(); }" +
                "function renderChips() {" +
                "  let h = `<button class='chip ${selectedClass==='ALL'?'active':''}' onclick=\"setClassFilter('ALL')\">Все классы (${(appData.students||[]).length})</button>`;" +
                "  (appData.classes || []).forEach(c => { const cnt = appData.students.filter(s => s.class_name === c.name).length; h += `<button class='chip ${selectedClass===c.name?'active':''}' onclick=\"setClassFilter('${c.name}')\">${c.name} (${cnt})</button>`; });" +
                "  document.getElementById('classFilterBar').innerHTML = h;" +
                "}" +
                "function renderStudents() {" +
                "  const q = (document.getElementById('globalSearch').value || '').toLowerCase();" +
                "  let h = '<tr><th>№</th><th>ФИО Ученика</th><th>Класс</th><th>Телефон</th><th>Ср. балл</th><th>Профиль</th></tr>'; let n = 1;" +
                "  (appData.students || []).forEach((s, idx) => {" +
                "    if ((selectedClass === 'ALL' || s.class_name === selectedClass) && (s.full_name.toLowerCase().includes(q) || s.phone.toLowerCase().includes(q))) {" +
                "      h += `<tr><td>${n++}</td><td><b>${s.full_name}</b></td><td><span class='badge b-purple'>${s.class_name}</span></td><td>${s.phone}</td><td><span class='badge b-green'>${s.avg_grade}</span></td><td><button class='prof-open-btn' onclick='openStudentModal(${idx})'>👤 Профиль</button></td></tr>`;" +
                "    }" +
                "  });" +
                "  document.getElementById('studentsTable').innerHTML = h;" +
                "}" +
                "function filterJournalStudents() {" +
                "  const cid = document.getElementById('journalClassFilter').value;" +
                "  const list = (appData.students || []).filter(s => cid === 'ALL' || String(s.class_id) === String(cid));" +
                "  document.getElementById('gradeStudentSelect').innerHTML = list.map(s => `<option value='${s.id}'>[${s.class_name}] ${s.full_name}</option>`).join('');" +
                "}" +

                "function loadData() {" +
                "  fetch('/api/data').then(r => r.json()).then(data => {" +
                "    appData = data;" +
                "    const badge = document.getElementById('dbStatusBadge');" +
                "    if (data.dbConnected) { badge.className = 'db-pill'; badge.innerHTML = '🟢 pgAdmin: Прямая связь<br>База: school_db • Уч.: ' + (data.students||[]).length; }" +
                "    else { badge.className = 'db-pill err'; badge.innerHTML = '🔴 Ошибка pgAdmin:<br>' + (data.dbError || 'Нет доступа'); }" +
                "    document.getElementById('stTotal').innerText = (data.students || []).length;" +
                "    if (!dropdownsInitialized && data.students && data.students.length > 0) {" +
                "      dropdownsInitialized = true;" +
                "      filterJournalStudents();" +
                "      document.getElementById('attStudentSelect').innerHTML = data.students.map(s => `<option value='${s.id}'>[${s.class_name}] ${s.full_name}</option>`).join('');" +
                "    }" +
                "    renderChips(); renderStudents();" +
                "    let tHtml = '<tr><th>№</th><th>ФИО Преподавателя</th><th>Предмет</th><th>Телефон</th><th>Нагрузка</th><th>Профиль</th></tr>';" +
                "    (data.teachers || []).forEach((t, idx) => { tHtml += `<tr><td>${t.id}</td><td><b>${t.full_name}</b></td><td>${t.specialization}</td><td><b>${t.phone}</b></td><td><span class='badge b-purple'>${t.workload_hours} ч/нед</span></td><td><button class='prof-open-btn' onclick='openTeacherModal(${idx})'>👤 Профиль</button></td></tr>`; });" +
                "    document.getElementById('teachersTable').innerHTML = tHtml;" +
                "    let gHtml = '<tr><th>Дата</th><th>Ученик</th><th>Класс</th><th>Предмет</th><th>Оценка</th><th>Комментарий</th><th>Учитель</th><th></th></tr>';" +
                "    (data.grades || []).forEach(g => { const bc = g.grade >= 5 ? 'b-green' : (g.grade == 4 ? 'b-purple' : 'b-amber'); gHtml += `<tr><td>${g.date_str}</td><td><b>${g.student_name}</b></td><td>${g.class_name}</td><td>${g.subject_name}</td><td><span class='badge ${bc}'>${g.grade}</span></td><td>${g.comment}</td><td>${g.teacher_name}</td><td><button class='del-btn' onclick='deleteGrade(${g.id})'>✕</button></td></tr>`; });" +
                "    document.getElementById('gradesTable').innerHTML = gHtml;" +
                "    let scHtml = '<tr><th>Класс</th><th>День</th><th>Время</th><th>Предмет</th><th>Преподаватель</th><th>Кабинет</th></tr>';" +
                "    (data.schedules || []).forEach(s => { scHtml += `<tr><td><b>${s.class_name}</b></td><td>${s.day_of_week}</td><td>${s.start_time}</td><td>${s.subject_name}</td><td>${s.teacher_name}</td><td>${s.room}</td></tr>`; });" +
                "    document.getElementById('scheduleTable').innerHTML = scHtml; document.getElementById('homeSchedulePreview').innerHTML = scHtml;" +
                "    let hwHtml = '<tr><th>Класс</th><th>Предмет</th><th>Тема</th><th>Описание</th><th>Срок</th></tr>';" +
                "    (data.homework || []).forEach(h => { hwHtml += `<tr><td><b>${h.class_name}</b></td><td>${h.subject_name}</td><td><b>${h.title}</b></td><td>${h.description}</td><td><span class='badge b-amber'>${h.due_date}</span></td></tr>`; });" +
                "    document.getElementById('homeworkTable').innerHTML = hwHtml;" +
                "    let attHtml = '<tr><th>Дата</th><th>Ученик</th><th>Класс</th><th>Статус</th><th>Примечание</th></tr>';" +
                "    (data.attendance || []).forEach(a => { const bc = a.status === 'Present' ? 'b-green' : (a.status === 'Late' ? 'b-amber' : 'b-red'); attHtml += `<tr><td>${a.date_str}</td><td><b>${a.student_name}</b></td><td>${a.class_name}</td><td><span class='badge ${bc}'>${a.status}</span></td><td>${a.reason}</td></tr>`; });" +
                "    document.getElementById('attendanceTable').innerHTML = attHtml;" +
                "    let lHtml = ''; (data.logs || []).forEach(l => { lHtml += `<div><span style='color:#6b7280'>[${l.time_str}]</span> <b style='color:#34d399'>[${l.action_type}]</b> Таблица <b>${l.table_name}</b> ➔ ${l.description}</div>`; });" +
                "    document.getElementById('logBox').innerHTML = lHtml || 'Ожидание транзакций...';" +
                "  });" +
                "}" +
                "loadData(); setInterval(loadData, 3500);" +
                "</script></body></html>";
    }
}
