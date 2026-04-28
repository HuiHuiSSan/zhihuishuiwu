package org.htzh.common.jetlinks.iot.entity.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.reactivestreams.Subscription;
import reactor.core.CoreSubscriber;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;

import javax.annotation.Nonnull;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;

import org.htzh.common.jetlinks.common.entity.Term;

@Getter
@Setter
public class TimerSpec implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "触发方式")
    @NotNull
    private Trigger trigger;

    @Schema(description = "使用日程标签进行触发")
    private Set<String> scheduleTags;

    //Cron表达式
    @Schema(description = "触发方式为[cron]时不能为空")
    private String cron;

    @Schema(description = "执行的时间.为空则表示每天,触发方式为[week]则为1-7,触发方式为[month]时则为1-31")
    private Set<Integer> when;

    @Schema(description = "执行模式,一次还是周期执行")
    private ExecuteMod mod;

    @Schema(description = "执行模式为[period]时不能为空")
    private Period period;

    @Schema(description = "执行模式为[period]时不能与period同时为空")
    private List<Period> periods;

    @Schema(description = "执行模式为[once]时不能为空")
    private Once once;

    @Schema(description = "组合触发配置列表")
    private Multi multi;

    public static TimerSpec cron(String cron) {
        TimerSpec spec = new TimerSpec();
        spec.cron = cron;
        spec.trigger = Trigger.cron;
        return spec;
    }

    public List<Period> periods() {
        List<Period> list = new ArrayList<>(1);
        if (periods != null) {
            list.addAll(periods);
        }
        if (period != null) {
            list.add(period);
        }
        return list;
    }

    public Predicate<LocalDateTime> createRangeFilter() {
        if (CollectionUtils.isEmpty(when)) {
            return ignore -> true;
        }
        if (trigger == Trigger.week) {
            return date -> when.contains(date.getDayOfWeek().getValue());
        } else if (trigger == Trigger.month) {
            return date -> when.contains(date.getDayOfMonth());
        }
        return ignore -> true;
    }

    public Predicate<LocalDateTime> createTimeFilter() {
        Predicate<LocalDateTime> range = createRangeFilter();
        if (mod == ExecuteMod.period) {
            Predicate<LocalDateTime> predicate = null;
            //可能多个周期
            for (Period period : periods()) {
                //周期执行指定了to,表示只在时间范围段内执行
                LocalTime to = period.toLocalTime();
                LocalTime from = period.fromLocalTime();
                Predicate<LocalDateTime> _predicate = time -> !time.toLocalTime().isBefore(from);
                if (to != null) {
                    _predicate = _predicate.and(time -> !time.toLocalTime().isAfter(to));
                }
                if (predicate == null) {
                    predicate = _predicate;
                } else {
                    predicate = _predicate.or(predicate);
                }
            }
            if (predicate == null) {
                return range;
            }
            return predicate.and(range);
        }
        if (mod == ExecuteMod.once) {
            LocalTime onceTime = once.localTime();
            Predicate<LocalDateTime> predicate
                = time -> compareOnceTime(time.toLocalTime(), onceTime) == 0;
            return predicate.and(range);
        }
        return range;
    }

    public int compareOnceTime(LocalTime time1, LocalTime time2) {
        int cmp = Integer.compare(time1.getHour(), time2.getHour());
        if (cmp == 0) {
            cmp = Integer.compare(time1.getMinute(), time2.getMinute());
            if (cmp == 0) {
                cmp = Integer.compare(time1.getSecond(), time2.getSecond());
                //不比较纳秒
            }
        }
        return cmp;
    }





    @Getter
    @Setter
    @AllArgsConstructor(staticName = "of")
    @NoArgsConstructor
    public static class Once implements Serializable {
        private static final long serialVersionUID = 1L;
        //时间点
        @Schema(description = "时间点.格式:[hh:mm],或者[hh:mm:ss]")
        @NotBlank
        private String time;

        public LocalTime localTime() {
            return parsTime(time);
        }
    }

    @Getter
    @Setter
    public static class Period implements Serializable {
        private static final long serialVersionUID = 1L;
        //周期执行的时间区间
        @Schema(description = "执行时间范围从.格式:[hh:mm],或者[hh:mm:ss]")
        private String from;
        @Schema(description = "执行时间范围止.格式:[hh:mm],或者[hh:mm:ss]")
        private String to;

        @Schema(description = "周期值，如:每[every][unit]执行一次")
        private int every;

        @Schema(description = "周期执行单位")
        private PeriodUnit unit;

        public LocalTime fromLocalTime() {
            return parsTime(from);
        }

        public LocalTime toLocalTime() {
            return parsTime(to);
        }

    }

    @Getter
    @Setter
    public static class Multi implements Serializable {
        private static final long serialVersionUID = 1L;

        @Schema(description = "组合触发配置列表")
        private List<TimerSpec> spec;

        @Schema(description = "多个触发的关系。and、or")
        private Term.Type type = Term.Type.or;

        @Schema(description = "组合触发时，只触发一次的最小时间间隔")
        private int timeSpanSecond = 2;
    }

    private static LocalTime parsTime(String time) {
        return LocalTime.parse(time);
    }



    static int MAX_IT_TIMES = 10000;















    @AllArgsConstructor
    static class TimerFlux extends Flux<Long> {
        final Function<ZonedDateTime, Duration> spec;
        final Scheduler scheduler;

        @Override
        public void subscribe(@Nonnull CoreSubscriber<? super Long> coreSubscriber) {

            TimerSubscriber subscriber = new TimerSubscriber(spec, scheduler, coreSubscriber);
            coreSubscriber.onSubscribe(subscriber);
        }
    }

    static class TimerSubscriber implements Subscription {
        final Function<ZonedDateTime, Duration> spec;
        final CoreSubscriber<? super Long> subscriber;
        final Scheduler scheduler;
        long count;
        Disposable scheduling;

        public TimerSubscriber(Function<ZonedDateTime, Duration> spec,
                               Scheduler scheduler,
                               CoreSubscriber<? super Long> subscriber) {
            this.scheduler = scheduler;
            this.spec = spec;
            this.subscriber = subscriber;
        }


        @Override
        public void request(long l) {
            trySchedule();
        }

        @Override
        public void cancel() {
            if (scheduling != null) {
                scheduling.dispose();
            }
        }

        public void onNext() {

            if (canSchedule()) {
                subscriber.onNext(count++);
            }
            trySchedule();
        }

        void trySchedule() {
            if (scheduling != null) {
                scheduling.dispose();
            }

            ZonedDateTime now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(scheduler.now(TimeUnit.MILLISECONDS)), ZoneId.systemDefault());
            Duration delay = spec.apply(now);

            scheduling = scheduler
                .schedule(
                    this::onNext,
                    delay.toMillis(),
                    TimeUnit.MILLISECONDS
                );
        }

        protected boolean canSchedule() {
            return true;
        }


    }

    public enum Trigger {
        //按周
        week,
        //按月
        month,
        //cron表达式
        cron,
        /**
         * 按日历
         */
        calender,
        // 多个触发组合
        multi
    }

    public enum ExecuteMod {
        period,
        once
    }

    @AllArgsConstructor
    public enum PeriodUnit {
        seconds(ChronoUnit.SECONDS),
        minutes(ChronoUnit.MINUTES),
        hours(ChronoUnit.HOURS);
        private final TemporalUnit temporal;

    }
}
