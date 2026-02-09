package com.motiveschina.erp.framework.utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class QPSCalculator {
    private final Map<String, RollingNumber> numbers = new ConcurrentHashMap<>();

    /**
     * 槽位的数量
     */
    private final int sizeOfBuckets;
    /**
     * 时间片，单位毫秒
     */
    private final int unitOfTimeSlice;

    public QPSCalculator(int sizeOfBuckets, int unitOfTimeSlice) {
        this.sizeOfBuckets = sizeOfBuckets;
        this.unitOfTimeSlice = unitOfTimeSlice;
    }

    /**
     * 初始化一个统计指标
     *
     * @param name            指标名
     * @param sizeOfBuckets   统计数量
     * @param unitOfTimeSlice 时间间隔
     */
    public void initNumber(String name, int sizeOfBuckets, int unitOfTimeSlice) {
        this.numbers.put(name, new RollingNumber(sizeOfBuckets, unitOfTimeSlice));
    }

    public void initNumber(String name) {
        this.numbers.put(name, defaultNumber());
    }

    public void pass(String name) {
        RollingNumber number = this.numbers.computeIfAbsent(name, s -> defaultNumber());
        number.record();
    }

    public double avg(String name) {
        RollingNumber number = this.numbers.computeIfAbsent(name, s -> defaultNumber());
        return number.avg();
    }

    public long current(String name) {
        RollingNumber number = this.numbers.computeIfAbsent(name, s -> defaultNumber());
        return number.getCurrentBucket().countTotalPassed();
    }


    public List<Long> list(String name) {
        RollingNumber number = this.numbers.computeIfAbsent(name, s -> defaultNumber());
        return number.list().stream().map(Bucket::countTotalPassed).collect(Collectors.toList());
    }

    private RollingNumber defaultNumber() {
        return new RollingNumber(sizeOfBuckets, unitOfTimeSlice);
    }


    private static final class RollingNumber {
        /**
         * 槽位的数量
         */
        private final int sizeOfBuckets;
        /**
         * 时间片，单位毫秒
         */
        private final int unitOfTimeSlice;
        /**
         * 用于判断是否可跳过锁争抢
         */
        private final int timeSliceUsedToCheckIfPossibleToBypass;
        /**
         * 槽位
         */
        private final Bucket[] buckets;
        /**
         * 进入下一个槽位时使用的锁
         */
        private final ReentrantLock enterNextBucketLock;
        /**
         * 目标槽位的位置
         */
        private volatile Integer targetBucketPosition;
        /**
         * 接近目标槽位最新更新时间的时间
         */
        private volatile Long latestPassedTimeCloseToTargetBucket;

        /**
         * 默认60个槽位，槽位的时间片为1000毫秒
         */
        public RollingNumber() {
            this(60, 1000);
        }

        /**
         * 初始化Bucket数量与每个Bucket的时间片等
         */
        public RollingNumber(int sizeOfBuckets, int unitOfTimeSlice) {
            this.latestPassedTimeCloseToTargetBucket = System.currentTimeMillis() - (2L * unitOfTimeSlice);
            this.targetBucketPosition = null;
            this.sizeOfBuckets = sizeOfBuckets;
            this.unitOfTimeSlice = unitOfTimeSlice;
            this.enterNextBucketLock = new ReentrantLock();
            this.buckets = new Bucket[sizeOfBuckets];
            this.timeSliceUsedToCheckIfPossibleToBypass = 3 * unitOfTimeSlice;
            for (int i = 0; i < sizeOfBuckets; i++) {
                this.buckets[i] = new Bucket();
            }
        }


        private void record() {
            Bucket currentBucket = getCurrentBucket();
            currentBucket.pass();
        }

        private Bucket getCurrentBucket() {
            long passTime = System.currentTimeMillis();
            if (targetBucketPosition == null) {
                targetBucketPosition = (int) (passTime / unitOfTimeSlice) % sizeOfBuckets;
            }
            Bucket currentBucket = buckets[targetBucketPosition];
            if (passTime - latestPassedTimeCloseToTargetBucket >= unitOfTimeSlice) {
                if (enterNextBucketLock.isLocked() && (passTime - latestPassedTimeCloseToTargetBucket) < timeSliceUsedToCheckIfPossibleToBypass) {
                } else {
                    try {
                        enterNextBucketLock.lock();
                        if (passTime - latestPassedTimeCloseToTargetBucket >= unitOfTimeSlice) {
                            int nextTargetBucketPosition = (int) (passTime / unitOfTimeSlice) % sizeOfBuckets;
                            Bucket nextBucket = buckets[nextTargetBucketPosition];
                            if (nextBucket.equals(currentBucket)) {
                                if (passTime - latestPassedTimeCloseToTargetBucket >= unitOfTimeSlice) {
                                    latestPassedTimeCloseToTargetBucket = passTime;
                                }
                            } else {
                                nextBucket.reset(passTime);
                                targetBucketPosition = nextTargetBucketPosition;
                                latestPassedTimeCloseToTargetBucket = passTime;
                            }
                        } else {
                            currentBucket = buckets[targetBucketPosition];
                        }
                    } finally {
                        enterNextBucketLock.unlock();
                    }
                }
            }
            return currentBucket;
        }


        public Bucket[] getBuckets() {
            return buckets;
        }

        public List<Bucket> list() {
            long minTime = System.currentTimeMillis() - (long) this.unitOfTimeSlice * this.sizeOfBuckets;
            List<Bucket> list = new ArrayList<>();
            for (Bucket bucket : this.buckets) {
                if (bucket.getLatestPassedTime() >= minTime) {
                    list.add(bucket);
                }
            }
            return list;
        }

        public long sum() {
            long sum = 0;
            List<Bucket> buckets = list();
            buckets.sort((o1, o2) -> (int) (o1.getLatestPassedTime() - o2.getLatestPassedTime()));
            for (Bucket value : buckets) {
                sum += value.countTotalPassed();
            }
            return sum;
        }

        public double avg() {
            List<Bucket> buckets = list();
            long sum = 0;
            for (Bucket value : buckets) {
                sum += value.countTotalPassed();
            }
            if (buckets.isEmpty()) {
                return 0;
            }
            if (sum == 0) {
                return 0;
            }
            return Math.ceil((double) sum / buckets.size());
        }
    }

    private static class Bucket implements Serializable {

        private static final long serialVersionUID = -9085720164508215774L;
        private final LongAdder longAdder;
        private Long latestPassedTime;

        public Bucket() {
            this.latestPassedTime = System.currentTimeMillis();
            this.longAdder = new LongAdder();
        }

        public void pass() {
            longAdder.add(1);
        }

        public long countTotalPassed() {
            return longAdder.sum();
        }

        public long getLatestPassedTime() {
            return latestPassedTime;
        }

        public void reset(long latestPassedTime) {
            this.longAdder.reset();
            this.latestPassedTime = latestPassedTime;
        }
    }


}
