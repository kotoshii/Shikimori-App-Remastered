package com.gnoemes.shikimori.utils.date;

public interface DateTimeResourceProvider {

    /**
     * Returns "Today" string
     */
    String getTodayMessage();

    /**
     * Returns "Tomorrow" string
     */
    String getTomorrowMessage();

    /**
     * Returns format string
     * <p>
     * example: Today, 18 april
     */
    String getCalendarDateFormat();

    String getFallString();

    String getWinterString();

    String getSpringString();

    String getSummerString();

    String getYesterdayMessage();

    String getDaysAgoString(int days);

    String getMonthsAgoString(int months);

    String getYearsAgoString(int years);

    String getHoursAgoString(int hours);

    String getMinutesAgoString(int minutes);

    /**
     * «вчера, 21:59»
     */
    String getYesterdayTimeString(String time);

    /**
     * «сейчас на сайте»
     */
    String getOnlineNowString();

    /**
     * «в сети: 2 часа назад»
     */
    String getLastOnlineString(String time);

    String getMonthString(int month);

    /**
     * The month after a day's number: «12 нояб.», «3 марта»
     */
    String getMonthOfDateString(int month);
}
