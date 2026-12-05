// Generates UML class diagrams (Graphviz) from compiled classes by reflection.
// Used by generate-class-diagrams.sh; not part of the shop itself.
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/** Emits a Graphviz UML class diagram for the given packages from compiled classes. */
public class ClassDiagramGen {
    static String root; static Set<String> all = new TreeSet<>(); static Set<String> compact = Set.of();
    static boolean matches(String n, List<String> spec) {
        String pkg = n.substring(0, n.lastIndexOf('.'));
        for (String x : spec) { if (x.endsWith(".*") ? pkg.equals(x.substring(0, x.length() - 2)) : n.equals(x)) return true; }
        return false;
    }
    public static void main(String[] a) throws Exception {
        root = a[0]; String title = a[1]; String out = a[2];
        List<String> fullSpec = Arrays.asList(a[3].split(","));
        List<String> compactSpec = a.length > 4 && !a[4].isEmpty() ? Arrays.asList(a[4].split(",")) : List.of();
        try (Stream<Path> s = Files.walk(Paths.get(root))) {
            s.filter(p -> p.toString().endsWith(".class") && !p.getFileName().toString().contains("$"))
             .forEach(p -> all.add(Paths.get(root).relativize(p).toString().replace('/', '.').replace(".class", "")));
        }
        List<Class<?>> shown = new ArrayList<>();
        Set<String> compactNames = new HashSet<>();
        for (String n : all) {
            if (matches(n, fullSpec)) shown.add(Class.forName(n));
            else if (matches(n, compactSpec)) { shown.add(Class.forName(n)); compactNames.add(n); }
        }
        compact = compactNames;
        Set<Class<?>> shownSet = new HashSet<>(shown);
        StringBuilder sb = new StringBuilder();
        sb.append("digraph G {\n  graph [rankdir=" + System.getProperty("rankdir", "BT") + ", fontname=\"DejaVu Sans\", fontsize=11, nodesep=0.35, ranksep=0.6, label=<<b>" + title + "</b>>, labelloc=t, splines=true, newrank=true];\n");
        sb.append("  node [shape=plain, fontname=\"DejaVu Sans\", fontsize=9];\n  edge [fontname=\"DejaVu Sans\", fontsize=8, color=\"#444444\"];\n");
        Map<String, List<Class<?>>> byPkg = new TreeMap<>();
        for (Class<?> c : shown) byPkg.computeIfAbsent(c.getPackageName(), k -> new ArrayList<>()).add(c);
        int i = 0;
        for (var e : byPkg.entrySet()) {
            sb.append("  subgraph cluster_" + (i++) + " {\n    label=<<i>" + e.getKey() + "</i>>; style=\"rounded,dashed\"; color=\"#9a9a9a\"; fontsize=9;\n");
            for (Class<?> c : e.getValue()) sb.append("    " + id(c) + " [label=<" + box(c, compact.contains(c.getName())) + ">];\n");
            sb.append("  }\n");
        }
        Set<String> edges = new LinkedHashSet<>();
        for (Class<?> c : shown) {
            Class<?> sup = c.getSuperclass();
            if (sup != null && shownSet.contains(sup)) edges.add(id(c) + " -> " + id(sup) + " [arrowhead=onormal, arrowsize=1.1];");
            for (Class<?> in : c.getInterfaces()) if (shownSet.contains(in))
                edges.add(id(c) + " -> " + id(in) + " [arrowhead=onormal, style=dashed, arrowsize=1.1];");
            if (compact.contains(c.getName())) continue;
            for (Field f : c.getDeclaredFields()) {
                if (f.isSynthetic() || Modifier.isStatic(f.getModifiers())) continue;
                Type t = f.getGenericType(); boolean many = isCollection(t);
                for (Class<?> target : refs(t)) {
                    if (!shownSet.contains(target) || target == c) continue;
                    if (Arrays.asList(System.getProperty("noedge", "").split(",")).contains(target.getName())) continue;
                    if (target.isEnum()) continue;
                    if (target.isRecord()) {
                        Class<?> byId = idTarget(target, shownSet);
                        if (byId == c) continue;
                        if (byId != null && Boolean.getBoolean("idrefs")) {
                            edges.add(id(c) + " -> " + id(byId) + " [arrowhead=vee, style=dashed, color=\"#777777\", headlabel=\"" + (many ? "*" : "1") + "\", label=\" " + f.getName() + "\"];");
                        } else if (target.getRecordComponents().length >= 2 && Boolean.getBoolean("idrefs")) {
                            edges.add(id(c) + " -> " + id(target) + " [dir=both, arrowtail=diamond, arrowhead=none, headlabel=\"" + (many ? "*" : "1") + "\", label=\" " + f.getName() + "\"];");
                        }
                        continue; // other value types stay as attributes
                    }
                    edges.add(id(c) + " -> " + id(target) + " [arrowhead=vee, taillabel=\"\", headlabel=\"" + (many ? "*" : "1") + "\", label=\" " + f.getName() + "\", constraint=true];");
                }
            }
        }
        for (String ed : edges) sb.append("  " + ed + "\n");
        sb.append("}\n");
        Files.writeString(Paths.get(out), sb.toString());
    }
    static boolean isCollection(Type t) {
        if (t instanceof ParameterizedType p) { Class<?> r = (Class<?>) p.getRawType(); return Collection.class.isAssignableFrom(r) || Map.class.isAssignableFrom(r); }
        return t instanceof Class<?> k && k.isArray();
    }
    static List<Class<?>> refs(Type t) {
        List<Class<?>> r = new ArrayList<>();
        if (t instanceof Class<?> k) { if (k.isArray()) r.addAll(refs(k.getComponentType())); else r.add(k); }
        else if (t instanceof ParameterizedType p) {
            Class<?> raw = (Class<?>) p.getRawType();
            if (Map.class.isAssignableFrom(raw)) { r.addAll(refs(p.getActualTypeArguments()[1])); }
            else if (Collection.class.isAssignableFrom(raw) || raw == Optional.class || raw.getName().startsWith("org.example")) {
                for (Type x : p.getActualTypeArguments()) r.addAll(refs(x));
                if (raw.getName().startsWith("org.example")) r.add(raw);
            }
        }
        return r;
    }
    static boolean declaresToString(Class<?> c) {
        try {
            Path p = Paths.get(System.getProperty("src"), c.getName().replace('.', '/') + ".java");
            return Files.readString(p).contains("public String toString()");
        } catch (Exception e) { return true; }
    }
    static Class<?> idTarget(Class<?> rec, Set<Class<?>> shown) {
        String n = rec.getSimpleName();
        if (!n.endsWith("Id") || n.length() <= 2) return null;
        String want = n.substring(0, n.length() - 2);
        for (Class<?> k : shown) if (k.getSimpleName().equals(want)) return k;
        return null;
    }
    static int WRAP = 64;
    static String wrap(String line) {
        if (line.length() <= WRAP) return esc(line);
        StringBuilder out = new StringBuilder(); StringBuilder cur = new StringBuilder();
        for (String part : line.split("(?<=, )")) {
            if (cur.length() + part.length() > WRAP && cur.length() > 0) {
                out.append(esc(cur.toString())).append("<br/>&#160;&#160;&#160;&#160;"); cur.setLength(0);
            }
            cur.append(part);
        }
        return out.append(esc(cur.toString())).toString();
    }
    static String id(Class<?> c) { return c.getName().replace('.', '_'); }
    static String esc(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
    static String simple(Type t) {
        String n = t.getTypeName();
        n = n.replaceAll("([a-z][a-z0-9_]*\\.)+([A-Z])", "$2");
        n = n.replace("$", ".");
        return n;
    }
    static String vis(int m) { return Modifier.isPublic(m) ? "+" : Modifier.isProtected(m) ? "#" : Modifier.isPrivate(m) ? "-" : "~"; }
    static String box(Class<?> c, boolean compact) {
        String stereo = c.isInterface() ? "«interface»" : c.isEnum() ? "«enumeration»" : c.isRecord() ? "«record»" : Modifier.isAbstract(c.getModifiers()) ? "«abstract»" : "";
        String bg = c.isInterface() ? "#EAF2FB" : c.isEnum() ? "#F3EEFA" : c.isRecord() ? "#EEF7EE" : "#FFF8E7";
        String name = esc(c.getSimpleName() + typeParams(c));
        if (c.isInterface() || Modifier.isAbstract(c.getModifiers()) && !c.isEnum()) name = "<i>" + name + "</i>";
        StringBuilder sb = new StringBuilder("<table border=\"1\" cellborder=\"0\" cellspacing=\"0\" cellpadding=\"3\" bgcolor=\"" + bg + "\" color=\"#555555\">");
        sb.append("<tr><td>" + (stereo.isEmpty() ? "" : "<font point-size=\"8\">" + esc(stereo) + "</font><br/>") + "<b>" + name + "</b></td></tr>");
        if (compact) return sb.append("</table>").toString();
        List<String> attrs = new ArrayList<>();
        if (c.isEnum()) for (Object k : c.getEnumConstants()) attrs.add(((Enum<?>) k).name());
        else for (Field f : c.getDeclaredFields()) {
            if (f.isSynthetic()) continue;
            boolean st = Modifier.isStatic(f.getModifiers());
            String line = wrap(vis(f.getModifiers()) + " " + f.getName() + ": " + simple(f.getGenericType()));
            attrs.add(st ? "<u>" + line + "</u>" : line);
        }
        List<String> ops = new ArrayList<>();
        if (!c.isInterface() && !c.isEnum()) for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            if (c.isRecord() && k.getParameterCount() == c.getRecordComponents().length) continue;
            if (Modifier.isPrivate(k.getModifiers()) && k.getParameterCount() == 0) continue;
            ops.add(wrap(vis(k.getModifiers()) + " «create» " + c.getSimpleName() + "(" + params(k.getParameters()) + ")"));
        }
        Set<String> recordAcc = c.isRecord() ? Arrays.stream(c.getRecordComponents()).map(RecordComponent::getName).collect(Collectors.toSet()) : Set.of();
        Method[] ms = c.getDeclaredMethods();
        Arrays.sort(ms, Comparator.comparingInt((Method m) -> Modifier.isPublic(m.getModifiers()) ? 0 : 1)
                .thenComparing(Method::getName).thenComparingInt(Method::getParameterCount));
        for (Method m : ms) {
            if (m.isSynthetic() || m.isBridge() || m.getName().startsWith("lambda$")) continue;
            if (c.isEnum() && (m.getName().equals("values") || m.getName().equals("valueOf"))) continue;
            if (recordAcc.contains(m.getName()) && m.getParameterCount() == 0) continue;
            if (c.isRecord() && List.of("equals", "hashCode").contains(m.getName())) continue;
            if (c.isRecord() && m.getName().equals("toString") && !declaresToString(c)) continue;
            String line = wrap(vis(m.getModifiers()) + " " + m.getName() + "(" + params(m.getParameters()) + "): " + simple(m.getGenericReturnType()));
            if (Modifier.isAbstract(m.getModifiers()) && !c.isInterface()) line = "<i>" + line + "</i>";
            ops.add(Modifier.isStatic(m.getModifiers()) ? "<u>" + line + "</u>" : line);
        }
        sb.append("<tr><td align=\"left\" balign=\"left\" border=\"1\" sides=\"t\">" + (attrs.isEmpty() ? " " : String.join("<br/>", attrs)) + "</td></tr>");
        sb.append("<tr><td align=\"left\" balign=\"left\" border=\"1\" sides=\"t\">" + (ops.isEmpty() ? " " : String.join("<br/>", ops)) + "</td></tr>");
        return sb.append("</table>").toString();
    }
    static String typeParams(Class<?> c) {
        TypeVariable<?>[] tp = c.getTypeParameters();
        return tp.length == 0 ? "" : "<" + Arrays.stream(tp).map(TypeVariable::getName).collect(Collectors.joining(", ")) + ">";
    }
    static String params(Parameter[] ps) {
        return Arrays.stream(ps).map(p -> p.getName() + ": " + simple(p.getParameterizedType())).collect(Collectors.joining(", "));
    }
}
