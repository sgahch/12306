/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.opengoofy.index12306.framework.starter.common.threadpool.support.eager;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 快速消费线程池（Eager模式线程池）
 * 核心特点：优先创建线程处理任务，而非先将任务放入队列
 * 适用于短任务场景，可减少任务等待时间，提高处理效率
 */
public class EagerThreadPoolExecutor extends ThreadPoolExecutor {

    /**
     * 已提交但未完成的任务计数器（原子操作保证线程安全）
     * 用于跟踪任务从提交到执行完成的全生命周期
     */
    private final AtomicInteger submittedTaskCount = new AtomicInteger(0);

    /**
     * 构造方法 - 初始化Eager模式线程池
     * 注意：必须使用自定义的TaskQueue作为工作队列，以配合实现Eager策略
     *
     * @param corePoolSize    核心线程数
     * @param maximumPoolSize 最大线程数
     * @param keepAliveTime   非核心线程空闲存活时间
     * @param unit            时间单位
     * @param workQueue       任务队列（必须为TaskQueue）
     * @param threadFactory   线程创建工厂
     * @param handler         拒绝策略处理器
     */
    public EagerThreadPoolExecutor(int corePoolSize,
                                   int maximumPoolSize,
                                   long keepAliveTime,
                                   TimeUnit unit,
                                   TaskQueue<Runnable> workQueue,
                                   ThreadFactory threadFactory,
                                   RejectedExecutionHandler handler) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
    }

    /**
     * 获取当前已提交但未完成的任务总数
     * 包含：队列中等待的任务 + 正在执行的任务
     * @return 任务计数
     */
    public int getSubmittedTaskCount() {
        return submittedTaskCount.get();
    }

    /**
     * 任务执行完成后回调（重写父类方法）
     * 功能：递减已提交任务计数器，保证计数准确性
     *
     * @param r 已执行的任务
     * @param t 任务执行过程中抛出的异常（无异常则为null）
     */
    @Override
    protected void afterExecute(Runnable r, Throwable t) {
        // 任务执行完成后，计数器减1
        submittedTaskCount.decrementAndGet();
    }

    /**
     * 提交任务执行（核心方法，重写父类逻辑）
     * 实现Eager策略：优先创建线程，而非先入队列
     *
     * @param command 待执行的任务
     * @throws RejectedExecutionException 当任务无法被接受时抛出
     */
    @Override
    public void execute(Runnable command) {
        if (command == null) {
            throw new NullPointerException();
        }
        // 任务提交时计数器加1，跟踪任务生命周期
        submittedTaskCount.incrementAndGet();
        try {
            // 尝试通过父类默认逻辑执行任务
            super.execute(command);
        } catch (RejectedExecutionException ex) {
            // 父类执行拒绝策略时，尝试通过自定义队列再次提交（核心逻辑）
            // 此处强转是安全的，因为构造方法限制了必须使用TaskQueue
            TaskQueue taskQueue = (TaskQueue) super.getQueue();
            try {
                // 尝试将任务放入队列（0超时等待）
                if (!taskQueue.retryOffer(command, 0, TimeUnit.MILLISECONDS)) {
                    // 队列仍无法接收任务，递减计数器并抛出异常
                    submittedTaskCount.decrementAndGet();
                    throw new RejectedExecutionException("队列已达最大容量，无法接收新任务", ex);
                }
            } catch (InterruptedException iex) {
                // 处理中断异常，恢复中断状态并抛出
                submittedTaskCount.decrementAndGet();
                Thread.currentThread().interrupt();
                throw new RejectedExecutionException("任务提交被中断", iex);
            }
        } catch (Exception ex) {
            // 处理其他异常，确保计数器准确性
            submittedTaskCount.decrementAndGet();
            throw ex;
        }
    }
}