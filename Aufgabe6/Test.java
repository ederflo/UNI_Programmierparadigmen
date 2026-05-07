import A6.Annotation.*;
import A6.Bees.Bee;
import A6.Bees.BeeU;
import A6.Bees.BeeV;
import A6.Bees.BeeW;
import A6.Plants.Plant;
import A6.Plants.PlantX;
import A6.Plants.PlantY;
import A6.Plants.PlantZ;
import A6.Set;
import A6.Simulation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Aufgabenaufteilung
 * David Hofauer: Annotationen, Zusicherungen, Großteil von Reflection
 * Sophie Nigl: Kompletter Simulationsprozess
 * Florian Eder: Implementierung von Bees, Plants, Set
 */


@getMemberName(name = "David Hofauer")
public class Test {
    private static Map<String, MemberStats> map = new HashMap<>();
    public static void main(String[] args) {


        System.out.println("------------ Kontext A ------------");
        for (int i = 0; i < 3; i++) {
            contextA();
        }

        System.out.println("\n\n\n");
        System.out.println("###############################################");
        System.out.println("\n\n\n");
        System.out.println("------------ Kontext B ------------");
        contextB();

        System.out.println("\n");
        System.out.println("###############################################");
        System.out.println("\n");
        System.out.println("------------ Aufgabenaufteilung ------------");
        System.out.println("David Hofauer: Annotationen, Zusicherungen, Großteil von Reflection");
        System.out.println("Sophie Nigl: Kompletter Simulationsprozess");
        System.out.println("Florian Eder: Implementierung von Bees, Plants, Set");
    }

    private static void contextA() {
        Simulation sim = new Simulation();
        sim.simulate();
    }

    private static void contextB() {

        Class<?>[] classes = {
                Bee.class, BeeU.class, BeeV.class, BeeW.class,
                Plant.class, PlantX.class, PlantY.class, PlantZ.class,
                Set.class, Set.SetIterator.class, Test.class,
                Simulation.class, getMemberName.class, Invariant.class,
                PostCondition.class, PreCondition.class, HistoryConstraint.class,
        };

        System.out.println("1. Namen aller zur Lösung selbst geschriebenen Klassen, Interfaces und Annotationen");
        for (Class<?> c : classes) {
            System.out.println("-" + c.getName());
        }

        System.out.println("\n\n2. Zuornung zwischen Klassen, Interfaces und Annotationen zu Hauptverantwortlichen");
        for (Class<?> c : classes) {
            getMemberName value = c.getAnnotation(getMemberName.class);
            String name = value.name();
            System.out.println("-" + c.getName() + ": " + name);
        }

        System.out.println("\n\n3. Signaturen von Methoden und Konstruktoren");
        for (Class<?> c : classes) {
            System.out.println(getClassDetails(c));
        }

        getMemberStats(classes);

        System.out.println("\n4. Anzahl Einheiten:");
        map.forEach((k, v) -> System.out.println("- " + k + ": " + v.units));

        System.out.println("\n5. Anzahl Methoden + Konstruktoren:");
        map.forEach((k, v) -> System.out.println("- " + k + ": " + v.methodsAndCtors));

        System.out.println("\n6. Anzahl Zusicherungen:");
        map.forEach((k, v) -> System.out.println("- " + k + ": " + v.assertions));
    }

    private static String getClassDetails(Class<?> c) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(c.getName()).append(" ===\n");

        appendTypeContracts(c, sb);

        for (Constructor<?> ctor : c.getDeclaredConstructors()) {
            sb.append("  Konstruktor: ").append(getSignature(ctor)).append("\n");
            appendExecutableContracts(ctor, sb);
        }

        for (Method m : c.getDeclaredMethods()) {
            sb.append("  Methode: ").append(getSignature(m)).append("\n");
            appendMethodContractsWithInheritance(c, m, sb);
        }

        sb.append("\n");
        return sb.toString();
    }

    private static String getSignature(Constructor<?> constructor) {
        return constructor.getName() + getParameters(constructor);
    }

    private static String getSignature(Method method) {
        return method.getReturnType().getSimpleName() + " " + method.getName() + getParameters(method);
    }

    private static String getParameters(Executable executable) {
        StringBuilder sb = new StringBuilder();
        sb.append("(");
        Class<?>[] parameterTypes = executable.getParameterTypes();
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType != parameterTypes[0])
                sb.append(", ");
            sb.append(parameterType.getSimpleName());
        }
        sb.append(")");
        return sb.toString();
    }

    private static void appendTypeContracts(Class<?> c, StringBuilder sb) {
        boolean any = false;

        Invariant inv = c.getAnnotation(Invariant.class);
        HistoryConstraint hc = c.getAnnotation(HistoryConstraint.class);

        if (inv != null || hc != null) {
            any = true;
            if (inv != null) {
                sb.append("    Invariant (").append(c.getSimpleName()).append("): ")
                        .append(inv.condition()).append("\n");
            }
            if (hc != null) {
                sb.append("    HistoryConstraint (").append(c.getSimpleName()).append("): ")
                        .append(hc.constraint()).append("\n");
            }
        }


        Class<?> superClass = c.getSuperclass();
        while (superClass != null && superClass != Object.class) {
            Invariant invSuper = superClass.getAnnotation(Invariant.class);
            HistoryConstraint hcSuper = superClass.getAnnotation(HistoryConstraint.class);
            if (invSuper != null || hcSuper != null) {
                if (!any) {
                    any = true;
                }
                if (invSuper != null) {
                    sb.append("    Invariant (geerbt von ")
                            .append(superClass.getSimpleName()).append("): ")
                            .append(invSuper.condition()).append("\n");
                }
                if (hcSuper != null) {
                    sb.append("    HistoryConstraint (geerbt von ")
                            .append(superClass.getSimpleName()).append("): ")
                            .append(hcSuper.constraint()).append("\n");
                }
            }
            superClass = superClass.getSuperclass();
        }

        for (Class<?> iface : c.getInterfaces()) {
            Invariant invIface = iface.getAnnotation(Invariant.class);
            HistoryConstraint hcIface = iface.getAnnotation(HistoryConstraint.class);
            if (invIface != null || hcIface != null) {
                if (invIface != null) {
                    sb.append("    Invariant (geerbt von Interface ")
                            .append(iface.getSimpleName()).append("): ")
                            .append(invIface.condition()).append("\n");
                }
                if (hcIface != null) {
                    sb.append("    HistoryConstraint (geerbt von Interface ")
                            .append(iface.getSimpleName()).append("): ")
                            .append(hcIface.constraint()).append("\n");
                }
            }
        }

        if (any) sb.append("\n");
    }
    private static void appendExecutableContracts(Executable exec, StringBuilder sb) {
        PreCondition pre = exec.getAnnotation(PreCondition.class);
        PostCondition post = exec.getAnnotation(PostCondition.class);
        String indent = "    ";

        if (pre == null && post == null) {
            return;
        }
        if (pre != null) {
            sb.append(indent).append("  Vorbedingung: ")
                    .append(pre.condition()).append("\n");
        }
        if (post != null) {
            sb.append(indent).append("  Nachbedingung: ")
                    .append(post.condition()).append("\n");
        }
    }

    private static void appendMethodContractsWithInheritance(Class<?> owner, Method m, StringBuilder sb) {
        String indent = "    ";

        PreCondition pre = m.getAnnotation(PreCondition.class);
        PostCondition post = m.getAnnotation(PostCondition.class);

        if (pre != null || post != null) {
            if (pre != null) {
                sb.append(indent).append("  Vorbedingung (")
                        .append(owner.getSimpleName()).append("): ")
                        .append(pre.condition()).append("\n");
            }
            if (post != null) {
                sb.append(indent).append("  Nachbedingung (")
                        .append(owner.getSimpleName()).append("): ")
                        .append(post.condition()).append("\n");
            }
        }
    }

    private static class MemberStats {
        int units;
        int methodsAndCtors;
        int assertions;
    }

    private static void getMemberStats(Class<?>[] classes) {
        for (Class<?> c : classes) {
            getMemberName m = c.getAnnotation(getMemberName.class);
            if (m == null) continue;

            MemberStats stats = map.computeIfAbsent(m.name(), k -> new MemberStats());

            stats.units++;


            if (!c.isInterface() && !c.isAnnotation()) {
                stats.methodsAndCtors += c.getDeclaredMethods().length;
                stats.methodsAndCtors += c.getDeclaredConstructors().length;
            }

            stats.assertions += countAssertionsInType(c);
        }
    }

    private static int countAssertionsInType(Class<?> c) {
        int count = 0;

        if (c.getAnnotation(Invariant.class) != null) count++;
        if (c.getAnnotation(HistoryConstraint.class) != null) count++;

        for (Constructor<?> ctor : c.getDeclaredConstructors()) {
            if (ctor.getAnnotation(PreCondition.class) != null) count++;
            if (ctor.getAnnotation(PostCondition.class) != null) count++;
        }

        for (Method m : c.getDeclaredMethods()) {
            if (m.getAnnotation(PreCondition.class) != null) count++;
            if (m.getAnnotation(PostCondition.class) != null) count++;
        }

        return count;
    }
}
