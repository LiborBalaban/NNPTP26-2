package cz.upce.fei.nnptp.taskpulse.report;

import cz.upce.fei.nnptp.taskpulse.domain.exception.ValidationException;

final class MinuteTotals {

    private MinuteTotals() {
    }

    static long addRecordedMinutes(long totalRecordedMinutes, long taskRecordedMinutes) {
        try {
            return Math.addExact(totalRecordedMinutes, taskRecordedMinutes);
        } catch (ArithmeticException e) {
            throw new ValidationException("Project total recorded minutes exceed the supported maximum of "
                    + Long.MAX_VALUE + " minutes");
        }
    }
}
