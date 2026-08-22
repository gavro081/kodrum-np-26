package day3;

import java.util.*;

class OperationNotSupportedException extends Exception {
    public OperationNotSupportedException(String message) {
        super(message);
    }
}

interface Examination {
    double getCost();
    String getDescription();
    boolean isSpecialistVisit();
}

class GeneralCheckupExamination implements Examination {
    @Override
    public double getCost() {
        return 1200;
    }

    @Override
    public String getDescription() {
        return "General medical checkup";
    }

    @Override
    public boolean isSpecialistVisit() {
        return false;
    }
}

class SpecialistExamination implements Examination {
    @Override
    public double getCost() {
        return 2000;
    }

    @Override
    public String getDescription() {
        return "Specialist medical examination";
    }

    @Override
    public boolean isSpecialistVisit() {
        return true;
    }
}

abstract class AnalysisDecorator implements Examination {
    protected final Examination wrapped;

    protected AnalysisDecorator(Examination wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public boolean isSpecialistVisit() {
        return wrapped.isSpecialistVisit();
    }
}

class BloodTestDecorator extends AnalysisDecorator {
    BloodTestDecorator(Examination wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 800;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + blood test";
    }
}

class UrineTestDecorator extends AnalysisDecorator {
    UrineTestDecorator(Examination wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 500;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + urine test";
    }
}

class UltrasoundDecorator extends AnalysisDecorator {
    UltrasoundDecorator(Examination wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 1300;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + ultrasound";
    }
}

class XRayDecorator extends AnalysisDecorator {
    XRayDecorator(Examination wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 1500;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + X-ray";
    }
}

class Visit {
    final String patientId;
    final String visitId;
    private final Set<String> addedAnalyses = new HashSet<>();
    private Examination examination;

    Visit(String patientId, String visitId, Examination examination) {
        this.patientId = patientId;
        this.visitId = visitId;
        this.examination = examination;
    }

    void addAnalysis(String analysisName, Examination decoratedExamination)
            throws OperationNotSupportedException {
        if (addedAnalyses.contains(analysisName)) {
            throw new OperationNotSupportedException(
                    "Diagnostic already added: " + analysisName);
        }
        addedAnalyses.add(analysisName);
        examination = decoratedExamination;
    }

    Examination getExamination() {
        return examination;
    }

    boolean isSpecialistVisit() {
        return examination.isSpecialistVisit();
    }

    double getCost() {
        return examination.getCost();
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %d", visitId, examination.getDescription(), (long) getCost());
    }
}

class Hospital {

    private final Map<String, Visit> visits = new HashMap<>();
    private final Map<String, List<Visit>> visitsByPatient = new HashMap<>();

    void generalCheckup(String patientId, String visitId) {
        Visit visit = new Visit(patientId, visitId, new GeneralCheckupExamination());
        visits.put(visit.visitId, visit);
        visitsByPatient.putIfAbsent(patientId, new ArrayList<>());
        List<Visit> visitList = visitsByPatient.get(patientId);
        visitList.add(visit);
    }

    void specialist(String patientId, String visitId) {
        Visit visit = new Visit(patientId, visitId, new SpecialistExamination());
        visits.put(visit.visitId, visit);
        visitsByPatient.putIfAbsent(patientId, new ArrayList<>());
        List<Visit> visitList = visitsByPatient.get(patientId);
        visitList.add(visit);
    }

    void addBloodTest(String visitId) throws OperationNotSupportedException {
        Visit visit = visits.get(visitId);
        Examination oldExamination = visit.getExamination();
        Examination newExamination =  new BloodTestDecorator(oldExamination);
        visit.addAnalysis("Blood", newExamination);
    }

    void addUrineTest(String visitId) throws OperationNotSupportedException {
        Visit visit = visits.get(visitId);
        // isto kako addBloodTest samo se vo edna linija namesto rascepkano vo poveke
        visit.addAnalysis("Urine test", new UrineTestDecorator(visit.getExamination()));
    }

    void addUltrasound(String visitId) throws OperationNotSupportedException {
        Visit visit = visits.get(visitId);
        // isto kako addBloodTest samo se vo edna linija namesto rascepkano vo poveke
        visit.addAnalysis("Ultrasound", new UltrasoundDecorator(visit.getExamination()));
    }

    void addXRay(String visitId) throws OperationNotSupportedException {
        Visit visit = visits.get(visitId);
        // proverka definirana vo zadacata
        if (!visit.isSpecialistVisit()) {
            throw new OperationNotSupportedException(
                    "X-ray allowed only after specialist examination");
        }
        // isto kako addBloodTest samo se vo edna linija namesto rascepkano vo poveke
        visit.addAnalysis("XRay", new XRayDecorator(visit.getExamination()));
    }

    double totalCostForPatient(String patientId) {
        return visitsByPatient.get(patientId)
                .stream().mapToDouble(v -> v.getCost()).sum();
    }

    int numberOfVisitsForPatient(String patientId) {
        return visitsByPatient.get(patientId).size();
    }

    double averageVisitCost() {
        return visits.values().stream().mapToDouble(v -> v.getCost()).average().getAsDouble();
    }

    void printVisits(String patientId) {
        visitsByPatient.get(patientId).stream()
                .sorted(Comparator.comparingDouble(Visit::getCost).reversed())
                .forEach(System.out::println);
    }
}

public class HospitalTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Hospital hospital = new Hospital();

        while (sc.hasNext()) {
            String command = sc.next();

            try {
                switch (command) {

                    case "generalCheckup":
                        hospital.generalCheckup(sc.next(), sc.next());
                        break;

                    case "specialist":
                        hospital.specialist(sc.next(), sc.next());
                        break;

                    case "addBloodTest":
                        hospital.addBloodTest(sc.next());
                        break;

                    case "addUrineTest":
                        hospital.addUrineTest(sc.next());
                        break;

                    case "addUltrasound":
                        hospital.addUltrasound(sc.next());
                        break;

                    case "addXRay":
                        hospital.addXRay(sc.next());
                        break;

                    case "totalCostForPatient":
                        System.out.println(
                                hospital.totalCostForPatient(sc.next())
                        );
                        break;

                    case "numberOfVisitsForPatient":
                        System.out.println(
                                hospital.numberOfVisitsForPatient(sc.next())
                        );
                        break;

                    case "averageVisitCost":
                        System.out.println(
                                hospital.averageVisitCost()
                        );
                        break;

                    case "printVisits":
                        hospital.printVisits(sc.next());
                        break;

                    case "END":
                        return;
                }
            } catch (OperationNotSupportedException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
