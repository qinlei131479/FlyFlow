package cc.flyflow.core.flowable;

import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.Duration;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Calendar;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/22 7:32
 */
public class DurationWorkDayImpl extends javax.xml.datatype.Duration {
    /**
     * Returns the sign of this duration in -1,0, or 1.
     *
     * @return -1 if this duration is negative, 0 if the duration is zero,
     * and 1 if the duration is positive.
     */
    @Override
    public int getSign() {
        return 0;
    }

    /**
     * Gets the value of a field.
     * <p>
     * Fields of a duration object may contain arbitrary large value.
     * Therefore this method is designed to return a {@link Number} object.
     * <p>
     * In case of YEARS, MONTHS, DAYS, HOURS, and MINUTES, the returned
     * number will be a non-negative integer. In case of seconds,
     * the returned number may be a non-negative decimal value.
     *
     * @param field one of the six Field constants (YEARS,MONTHS,DAYS,HOURS,
     *              MINUTES, or SECONDS.)
     * @return If the specified field is present, this method returns
     * a non-null non-negative {@link Number} object that
     * represents its value. If it is not present, return null.
     * For YEARS, MONTHS, DAYS, HOURS, and MINUTES, this method
     * returns a {@link BigInteger} object. For SECONDS, this
     * method returns a {@link BigDecimal}.
     * @throws NullPointerException If the {@code field} is {@code null}.
     */
    @Override
    public Number getField(DatatypeConstants.Field field) {
        return null;
    }

    /**
     * Checks if a field is set.
     * <p>
     * A field of a duration object may or may not be present.
     * This method can be used to test if a field is present.
     *
     * @param field one of the six Field constants (YEARS,MONTHS,DAYS,HOURS,
     *              MINUTES, or SECONDS.)
     * @return true if the field is present. false if not.
     * @throws NullPointerException If the field parameter is null.
     */
    @Override
    public boolean isSet(DatatypeConstants.Field field) {
        return false;
    }

    /**
     * Computes a new duration whose value is {@code this+rhs}.
     *
     * <p>For example,
     * <pre>
     * "1 day" + "-3 days" = "-2 days"
     * "1 year" + "1 day" = "1 year and 1 day"
     * "-(1 hour,50 minutes)" + "-20 minutes" = "-(1 hours,70 minutes)"
     * "15 hours" + "-3 days" = "-(2 days,9 hours)"
     * "1 year" + "-1 day" = IllegalStateException
     * </pre>
     *
     * <p>Since there's no way to meaningfully subtract 1 day from 1 month,
     * there are cases where the operation fails in
     * {@link IllegalStateException}.
     *
     * <p>
     * Formally, the computation is defined as follows.
     * <p>
     * Firstly, we can assume that two {@code Duration}s to be added
     * are both positive without losing generality (i.e.,
     * {@code (-X)+Y=Y-X}, {@code X+(-Y)=X-Y},
     * {@code (-X)+(-Y)=-(X+Y)})
     *
     * <p>
     * Addition of two positive {@code Duration}s are simply defined as
     * field by field addition where missing fields are treated as 0.
     * <p>
     * A field of the resulting {@code Duration} will be unset if and
     * only if respective fields of two input {@code Duration}s are unset.
     * <p>
     * Note that {@code lhs.add(rhs)} will be always successful if
     * {@code lhs.signum()*rhs.signum()!=-1} or both of them are
     * normalized.
     *
     * @param rhs {@code Duration} to add to this {@code Duration}
     * @return non-null valid Duration object.
     * @throws NullPointerException  If the rhs parameter is null.
     * @throws IllegalStateException If two durations cannot be meaningfully added. For
     *                               example, adding negative one day to one month causes
     *                               this exception.
     * @see #subtract(Duration)
     */
    @Override
    public Duration add(Duration rhs) {
        return null;
    }

    /**
     * Adds this duration to a {@link Calendar} object.
     *
     * <p>
     * Calls {@link Calendar#add(int, int)} in the
     * order of YEARS, MONTHS, DAYS, HOURS, MINUTES, SECONDS, and MILLISECONDS
     * if those fields are present. Because the {@link Calendar} class
     * uses int to hold values, there are cases where this method
     * won't work correctly (for example if values of fields
     * exceed the range of int.)
     *
     * <p>
     * Also, since this duration class is a Gregorian duration, this
     * method will not work correctly if the given {@link Calendar}
     * object is based on some other calendar systems.
     *
     * <p>
     * Any fractional parts of this {@code Duration} object
     * beyond milliseconds will be simply ignored. For example, if
     * this duration is "P1.23456S", then 1 is added to SECONDS,
     * 234 is added to MILLISECONDS, and the rest will be unused.
     *
     * <p>
     * Note that because {@link Calendar#add(int, int)} is using
     * {@code int}, {@code Duration} with values beyond the
     * range of {@code int} in its fields
     * will cause overflow/underflow to the given {@link Calendar}.
     * {@link XMLGregorianCalendar#add(Duration)} provides the same
     * basic operation as this method while avoiding
     * the overflow/underflow issues.
     *
     * @param calendar A calendar object whose value will be modified.
     * @throws NullPointerException if the calendar parameter is null.
     */
    @Override
    public void addTo(Calendar calendar) {

    }

    /**
     * Computes a new duration whose value is {@code factor} times
     * longer than the value of this duration.
     *
     * <p>
     * For example,
     * <pre>
     * "P1M" (1 month) * "12" = "P12M" (12 months)
     * "PT1M" (1 min) * "0.3" = "PT18S" (18 seconds)
     * "P1M" (1 month) * "1.5" = IllegalStateException
     * </pre>
     *
     * <p>
     * Since the {@code Duration} class is immutable, this method
     * doesn't change the value of this object. It simply computes
     * a new Duration object and returns it.
     *
     * <p>
     * The operation will be performed field by field with the precision
     * of {@link BigDecimal}. Since all the fields except seconds are
     * restricted to hold integers,
     * any fraction produced by the computation will be
     * carried down toward the next lower unit. For example,
     * if you multiply "P1D" (1 day) with "0.5", then it will be 0.5 day,
     * which will be carried down to "PT12H" (12 hours).
     * When fractions of month cannot be meaningfully carried down
     * to days, or year to months, this will cause an
     * {@link IllegalStateException} to be thrown.
     * For example if you multiple one month by 0.5.
     *
     * <p>
     * To avoid {@link IllegalStateException}, use
     * the {@link #normalizeWith(Calendar)} method to remove the years
     * and months fields.
     *
     * @param factor to multiply by
     * @return returns a non-null valid {@code Duration} object
     * @throws IllegalStateException if operation produces fraction in
     *                               the months field.
     * @throws NullPointerException  if the {@code factor} parameter is
     *                               {@code null}.
     */
    @Override
    public Duration multiply(BigDecimal factor) {
        return null;
    }

    /**
     * Returns a new {@code Duration} object whose
     * value is {@code -this}.
     *
     * <p>
     * Since the {@code Duration} class is immutable, this method
     * doesn't change the value of this object. It simply computes
     * a new Duration object and returns it.
     *
     * @return always return a non-null valid {@code Duration} object.
     */
    @Override
    public Duration negate() {
        return null;
    }

    /**
     * Converts the years and months fields into the days field
     * by using a specific time instant as the reference point.
     *
     * <p>For example, duration of one month normalizes to 31 days
     * given the start time instance "July 8th 2003, 17:40:32".
     *
     * <p>Formally, the computation is done as follows:
     * <ol>
     *  <li>the given Calendar object is cloned</li>
     *  <li>the years, months and days fields will be added to the {@link Calendar} object
     *      by using the {@link Calendar#add(int, int)} method</li>
     *  <li>the difference between the two Calendars in computed in milliseconds and converted to days,
     *     if a remainder occurs due to Daylight Savings Time, it is discarded</li>
     *  <li>the computed days, along with the hours, minutes and seconds
     *      fields of this duration object is used to construct a new
     *      Duration object.</li>
     * </ol>
     *
     * <p>Note that since the Calendar class uses {@code int} to
     * hold the value of year and month, this method may produce
     * an unexpected result if this duration object holds
     * a very large value in the years or months fields.
     *
     * @param startTimeInstant {@code Calendar} reference point.
     * @return {@code Duration} of years and months of this {@code Duration} as days.
     * @throws NullPointerException If the startTimeInstant parameter is null.
     */
    @Override
    public Duration normalizeWith(Calendar startTimeInstant) {
        return null;
    }

    /**
     * Partial order relation comparison with this {@code Duration} instance.
     *
     * <p>Comparison result must be in accordance with
     * <a href="http://www.w3.org/TR/xmlschema-2/#duration-order">W3C XML Schema 1.0 Part 2, Section 3.2.7.6.2,
     * <i>Order relation on duration</i></a>.
     *
     * <p>Return:
     * <ul>
     *   <li>{@link DatatypeConstants#LESSER} if this {@code Duration} is shorter than {@code duration} parameter</li>
     *   <li>{@link DatatypeConstants#EQUAL} if this {@code Duration} is equal to {@code duration} parameter</li>
     *   <li>{@link DatatypeConstants#GREATER} if this {@code Duration} is longer than {@code duration} parameter</li>
     *   <li>{@link DatatypeConstants#INDETERMINATE} if a conclusive partial order relation cannot be determined</li>
     * </ul>
     *
     * @param duration to compare
     * @return the relationship between {@code this Duration} and {@code duration} parameter as
     * {@link DatatypeConstants#LESSER}, {@link DatatypeConstants#EQUAL}, {@link DatatypeConstants#GREATER}
     * or {@link DatatypeConstants#INDETERMINATE}.
     * @throws UnsupportedOperationException If the underlying implementation
     *                                       cannot reasonably process the request, e.g. W3C XML Schema allows for
     *                                       arbitrarily large/small/precise values, the request may be beyond the
     *                                       implementations capability.
     * @throws NullPointerException          if {@code duration} is {@code null}.
     * @see #isShorterThan(Duration)
     * @see #isLongerThan(Duration)
     */
    @Override
    public int compare(Duration duration) {
        return 0;
    }

    /**
     * Returns a hash code consistent with the definition of the equals method.
     *
     * @see Object#hashCode()
     */
    @Override
    public int hashCode() {
        return 0;
    }
}
