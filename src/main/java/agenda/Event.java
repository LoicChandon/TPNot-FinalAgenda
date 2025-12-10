package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Event {

    /**
     * The myTitle of this event
     */
    private String myTitle;
    
    /**
     * The starting time of the event
     */
    private LocalDateTime myStart;

    /**
     * The durarion of the event 
     */
    private Duration myDuration;

    //repetition of the event
    private Repetition myRepetition;


    /**
     * Constructs an event
     *
     * @param title the title of this event
     * @param start the start time of this event
     * @param duration the duration of this event
     */
    public Event(String title, LocalDateTime start, Duration duration) {
        this.myTitle = title;
        this.myStart = start;
        this.myDuration = duration;
    }

    public void setRepetition(ChronoUnit frequency) {
        this.myRepetition = new Repetition(frequency);
    }

    public void addException(LocalDate date) {
        if (myRepetition != null) {
            myRepetition.addException(date);
        }
    }

    public void setTermination(LocalDate terminationInclusive) {
        if (myRepetition != null) { //date de fin, fréquence répétition, date début
            myRepetition.setTermination(new Termination( myStart.toLocalDate(), myRepetition.getFrequency(),terminationInclusive));
        }
    }

    public void setTermination(long numberOfOccurrences) {
        if (myRepetition != null) { //pas de date fin directement, fréquence répétition, nb d'occurrences
            myRepetition.setTermination(new Termination(myStart.toLocalDate(),myRepetition.getFrequency(), numberOfOccurrences));
    }
            
    }

    public int getNumberOfOccurrences() {
        if (myRepetition != null && myRepetition.getTermination() != null) {
            return (int) myRepetition.getTermination().numberOfOccurrences();
        }
        return 0;
    }

    public LocalDate getTerminationDate() {
         if (myRepetition != null && myRepetition.getTermination() != null) {
            return myRepetition.getTermination().terminationDateInclusive();
        }
        return null;
    }

    /**
     * Tests if an event occurs on a given day
     *
     * @param aDay the day to test
     * @return true if the event occurs on that day, false otherwise
     */
public boolean isInDay(LocalDate aDay) {

        LocalDateTime eventEnd = myStart.plus(myDuration);
        LocalDateTime startDate = aDay.atStartOfDay();
        LocalDateTime endDate = aDay.plusDays(1).atStartOfDay();

        
        if (myRepetition == null) {
            return myStart.isBefore(endDate) && eventEnd.isAfter(startDate);
        }

        ChronoUnit frequency = myRepetition.getFrequency();
        LocalDate startDateOnly = myStart.toLocalDate();

        //verifier que jour = date de debut si repetition
        if (aDay.isBefore(startDateOnly)) {
            return false;
        }

        if (myRepetition.isException(aDay)) {
            return false;
        }

        // verifie la terminaison de la repetition 
        if (myRepetition.getTermination() != null) {
            LocalDate terminationDate = myRepetition.getTermination().terminationDateInclusive();
            if (terminationDate != null && aDay.isAfter(terminationDate.plusDays(1))) {
                return false;
            }
        }
        
        long durationDays = myDuration.toDays() + 1;
        
        for (long i = 0; i <= durationDays; i++) {
            LocalDate potentialStartDay = aDay.minusDays(i);
            
            if (potentialStartDay.isBefore(startDateOnly)) {
                continue;
            }
            
            if (myRepetition.isException(potentialStartDay)) {
                continue;
            }
            
            if (isValidOccurrence(potentialStartDay, startDateOnly, frequency)) {
                if (myRepetition.getTermination() != null) {
                    LocalDate terminationDate = myRepetition.getTermination().terminationDateInclusive();
                    if (potentialStartDay.isAfter(terminationDate)) {
                        continue;
                    }
                }
                
                LocalDateTime occurrenceStart = myStart.with(potentialStartDay);
                LocalDateTime occurrenceEnd = occurrenceStart.plus(myDuration);
                
                if (myStart.isBefore(endDate) && eventEnd.isAfter(startDate)) {
                    return true;
                }
            }
        }

        return true;
    }
   
    private boolean isValidOccurrence(LocalDate date, LocalDate startDateOnly, ChronoUnit frequency) {
        long between = frequency.between(startDateOnly, date);
        LocalDate expectedDate = startDateOnly.plus(between, frequency);
        return expectedDate.equals(date);
    }
    /**
     * @return the myTitle
     */
    public String getTitle() {
        return myTitle;
    }

    /**
     * @return the myStart
     */
    public LocalDateTime getStart() {
        return myStart;
    }


    /**
     * @return the myDuration
     */
    public Duration getDuration() {
        return myDuration;
    }

    @Override
    public String toString() {
        return "Event{title='%s', start=%s, duration=%s}".formatted(myTitle, myStart, myDuration);
    }
}
