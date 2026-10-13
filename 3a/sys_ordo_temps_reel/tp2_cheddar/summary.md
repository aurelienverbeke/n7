# Summary

## Exercise 1

#### Question 1

$T_1$ misses its deadline despite having the highest priority, due to $R_1$ possession by $T_4$.

#### Question 2

Priority Inheritance Protocol: a blocking task gives its priority to the blocked tasks.

Even worse.

#### Question 3

The ceiling priority is fixed and set to the priority level of the highest-priority task in the entire system that will ever attempt to acquire that specific resource.

As soon as a task locks a shared resource (such as a mutex), its priority is immediately raised to the pre-assigned ceiling priority of that resource.

Works.

## Exercise 2

Yes it is with Immediate Ceiling Inheritance Protocol.

## Exercise 3

#### Question 1

Schedulable.

#### Question 2

Non schedulable.

#### Question 3

$T_1$ doesn't prehempt on $T_2$ so they are synchronised on two different cores and only let 2 ticks avery 2 ticks to $T_3$ to run, which isn't enough.

## Exercise 4

No, only for the second job.

???

## Exercise 5

#### Question 1

Yes.

#### Question 2

Yes.
