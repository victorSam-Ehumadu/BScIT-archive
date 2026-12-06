# OPS700 Comprehensive Study Guide: Memory & Processor Management

---

# PART 1: MEMORY MANAGEMENT 🧠

## 1. Contiguous Memory Allocation Schemes

Before modern paging, operating systems allocated contiguous (unbroken) blocks of physical RAM to programs.

### A. Fixed Partitions (Static Partitioning) 🧱
RAM is divided into a fixed number of partitions when the system boots. Partitions can be equal-sized or unequal-sized, and **only one process** can occupy a partition at a time.

```text
Physical RAM (Fixed Partitions)
+-----------------------+
|   OS Kernel (100 KB)  |
+-----------------------+
| Partition 1 (200 KB)  | <--- Process A (150 KB) -> 50 KB wasted!
+-----------------------+
| Partition 2 (300 KB)  | <--- Process B (280 KB) -> 20 KB wasted!
+-----------------------+
| Partition 3 (500 KB)  | <--- [ Empty ]
+-----------------------+
```
* **Pros:** Very simple to implement; minimal OS overhead.
* **Cons:** Limits the degree of multiprogramming (fixed number of slots) and causes **internal fragmentation**.

### B. Dynamic Partitions (Variable Partitioning) 🌊
Memory is not pre-divided. When a process arrives, the OS carves out a partition of the **exact size** the process needs.

```text
Step 1: Processes arrive        Step 2: Process B finishes      Step 3: Process D (250K) arrives
+--------------------+          +--------------------+          +--------------------+
|     OS (100K)      |          |     OS (100K)      |          |     OS (100K)      |
+--------------------+          +--------------------+          +--------------------+
| Process A (200K)   |          | Process A (200K)   |          | Process A (200K)   |
+--------------------+          +--------------------+          +--------------------+
| Process B (300K)   |   --->   |   [ Hole: 300K ]   |   --->   | Process D (250K)   |
+--------------------+          +--------------------+          +--------------------+
| Process C (150K)   |          | Process C (150K)   |          |   [ Hole: 50K ]    |
+--------------------+          +--------------------+          +--------------------+
```
* **Pros:** No wasted space inside an allocated block.
* **Cons:** As processes enter and leave, RAM becomes checkered with small unused gaps ("holes"), causing **external fragmentation**.

---

## 2. Dynamic Placement Algorithms (First-Fit vs. Best-Fit) 🔍

When dynamic partitions leave multiple free holes in RAM, how does the OS choose which hole to assign to an incoming process?

**Scenario:** A new process requiring **$115\text{ KB}$** arrives. Free holes available in RAM are: **$100\text{ KB}$**, **$500\text{ KB}$**, **$200\text{ KB}$**, and **$300\text{ KB}$** (in that order).

1. **First-Fit 🏃:** Scans memory from the beginning and picks the **first hole** that is big enough.
   * *Choice:* Picks the **$500\text{ KB}$** hole (skips $100\text{ KB}$ because it's too small). Leaves a $385\text{ KB}$ hole.
   * *Pros/Cons:* Very fast, but tends to clutter the start of memory with small fragments.
2. **Best-Fit 🎯:** Scans the entire list and picks the **smallest hole** that is big enough (minimizing leftover space).
   * *Choice:* Picks the **$200\text{ KB}$** hole. Leaves a tiny $85\text{ KB}$ hole.
   * *Pros/Cons:* Slower (must search the whole list) and creates tiny, nearly unusable leftover slivers.
3. *(Bonus)* **Worst-Fit 🐘:** Picks the **largest available hole** ($500\text{ KB}$) so the leftover gap ($385\text{ KB}$) is still large enough to be useful later.

---

## 3. Fragmentation: Internal vs. External 🧩

| Feature | Internal Fragmentation | External Fragmentation |
| :--- | :--- | :--- |
| **Definition** | Wasted space **inside** an allocated memory block because the process is smaller than the block assigned to it. | Wasted space **outside** allocated blocks—total free memory is enough for a process, but it is split into non-contiguous holes. |
| **Visual Analogy** | Buying a large pizza box for a single slice of pizza. | Having 5 empty single seats scattered across a movie theater, so a family of 5 cannot sit together. |
| **Occurs In** | Fixed Partitions, Paging (last page). | Dynamic Partitions, Segmentation. |
| **Solution** | Use smaller partition/page sizes. | **Compaction** (shuffling processes together to merge holes) or **Paging**. |

---

## 4. Non-Contiguous Allocation: Paging, Demand Paging & Segmentation 📑

### A. Paging 📄
Eliminates external fragmentation by breaking memory into fixed, equal-sized chunks:
* **Frames:** Physical RAM divided into equal-sized blocks.
* **Pages:** Logical program memory divided into blocks of the **exact same size** as frames.
* **Page Table:** An index stored in RAM that maps each **Page Number ($p$)** to a physical **Frame Number ($f$)**.

```text
Logical Address: [ Page Number (p) | Offset (d) ]
                         |               |
                         v               | (copied unchanged)
                  +-------------+        |
                  | Page Table  |        |
                  +-------------+        |
                  | 0 -> Frame 4|        |
                  | 1 -> Frame 9|        v
                  +-------------+   [ Offset (d) ]
                         |               |
                         +-------+-------+
                                 |
                                 v
Physical Address: [ Frame Number (f) | Offset (d) ]
```

* **Address Formula:**
  $$\text{Physical Address} = (\text{Frame Number} \times \text{Page Size}) + \text{Offset}$$

### B. Demand Paging ⚡
An optimization of paging where pages are **only loaded into RAM when the program actually requests (demands) them** during execution.
* Each Page Table entry has a **Valid-Invalid Bit**:
  * `v` (Valid): Page is currently in RAM.
  * `i` (Invalid): Page is still on the hard drive.
* **Page Fault Sequence:**
  1. CPU requests a page marked `i` $\rightarrow$ Hardware triggers a **Page Fault Interrupt**.
  2. OS pauses the process, finds a free frame in RAM (or evicts one), and reads the page from disk into that frame.
  3. OS updates the Page Table with the frame number and flips the bit to `v`.
  4. CPU restarts the interrupted instruction.

### C. Segmentation 🗂️
Divides a program into logical, variable-sized units that match how a programmer thinks (e.g., Main Code, Stack, Heap, Symbol Table).
* **Logical Address:** `[ Segment Number (s) | Offset (d) ]`
* **Segment Table:** Stores two values for every segment:
  * **Base:** Starting physical address in RAM.
  * **Limit:** Length of the segment (used to check that $\text{Offset} < \text{Limit}$ for memory protection).
* **Address Formula:**
  $$\text{Physical Address} = \text{Base} + \text{Offset} \quad (\text{provided } \text{Offset} < \text{Limit})$$

---

## 5. Page Replacement Policies & The Working Set 🔄

When RAM is full and a **Page Fault** occurs, the OS must select a victim frame to evict.

### Worked Example (3 Frames)
**Reference String:** `7, 0, 1, 2, 0, 3, 0, 4` (8 page requests total)

#### 1. FIFO (First-In, First-Out) ⏳
Replaces the page that has been in RAM the **longest** (oldest arrival time).

| Step / Request | `7` | `0` | `1` | `2` | `0` | `3` | `0` | `4` |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Frame 1** | **7** | 7 | 7 | **2** | 2 | 2 | 2 | **4** |
| **Frame 2** | | **0** | 0 | 0 | 0 | **3** | 3 | 3 |
| **Frame 3** | | | **1** | 1 | 1 | 1 | **0** | 0 |
| **Status** | ⚡ | ⚡ | ⚡ | ⚡ | ✅ | ⚡ | ⚡ | ⚡ |

* **Interrupts (Faults):** $7$ | **Hits:** $1$ | **Failure Rate:** $\frac{7}{8} = 87.5\%$

#### 2. LRU (Least Recently Used) 🕒
Looks **backward in time** and replaces the page that has not been touched for the **longest period**.

| Step / Request | `7` | `0` | `1` | `2` | `0` | `3` | `0` | `4` |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Frame 1** | **7** | 7 | 7 | **2** | 2 | 2 | 2 | **4** |
| **Frame 2** | | **0** | 0 | 0 | 0 | 0 | 0 | 0 |
| **Frame 3** | | | **1** | 1 | 1 | **3** | 3 | 3 |
| **Status** | ⚡ | ⚡ | ⚡ | ⚡ | ✅ | ⚡ | ✅ | ⚡ |

* *Why did Step 6 (`3`) evict `1` instead of `0`?* Looking back from `3`, `0` was just used at Step 5, `2` at Step 4, and `1` farthest back at Step 3.
* **Interrupts (Faults):** $6$ | **Hits:** $2$ | **Failure Rate:** $\frac{6}{8} = 75\%$

### The Working Set Model 🎯
* **Locality of Reference:** Programs do not access memory randomly; they tend to cluster around a small set of pages for a period of time (e.g., inside a loop).
* **Working Set ($W(t, \Delta)$):** The set of unique pages a process has actively referenced within the most recent $\Delta$ (delta) memory accesses.
* **Thrashing Prevention:** If the OS gives a process fewer frames than its Working Set size, the process will constantly page-fault, spending more time swapping pages from disk than executing code (**Thrashing**). The OS monitors the working set to ensure each active process has enough frames.

---

## 6. Virtual Memory & How Windows Manages It 🪟

### What is Virtual Memory?
Virtual memory separates **logical memory** (as seen by the programmer) from **physical memory** (actual RAM sticks). By using a portion of the hard drive/SSD as an extension of RAM, the OS can:
1. Run programs larger than physical RAM.
2. Run more programs simultaneously.
3. Isolate each process in its own private virtual address space for security.

### How Windows Manages Virtual Memory
* **32-bit vs. 64-bit Address Space:** On 32-bit Windows, each process gets a **$4\text{ GB}$** virtual address space (typically split $2\text{ GB}$ for user mode and $2\text{ GB}$ for kernel mode). On 64-bit Windows, processes get up to **$128\text{ TB}$** of virtual address space.
* **Page Size:** Standard pages in Windows are **$4\text{ KB}$** (with support for $2\text{ MB}$ "Large Pages" for high-performance databases).
* **Paging File (`pagefile.sys`):** A hidden system file on the storage drive where Windows writes modified ("dirty") pages when physical RAM gets full.
* **Working Set Manager & Clock Algorithm:** Windows dynamically adjusts the number of physical frames assigned to each process (its Working Set). When RAM runs low, Windows trims pages from processes using a variation of the **Clock (Second-Chance) algorithm** (an efficient approximation of LRU using hardware reference bits) and moves idle pages to a **Standby List** or **Modified List** before writing them to `pagefile.sys`.

---
---

# PART 2: PROCESSOR MANAGEMENT ⚙️

## 1. Processes vs. Threads, Job States & The PCB

### Processes vs. Threads 🧵

| Feature | Process (Heavyweight) | Thread (Lightweight) |
| :--- | :--- | :--- |
| **Definition** | An independent program in execution with its own isolated resources. | The smallest unit of CPU execution inside a process. |
| **Memory Space** | Has its own separate virtual address space (Code, Data, Heap). | **Shares** the parent process's Code, Data, and Heap. |
| **Private Items** | Everything is private to the process. | Only has its own **Program Counter (PC)**, **Registers**, and **Stack**. |
| **Context Switch** | Expensive (slow—must flush memory mappings/TLB). | Fast and cheap (stays within the same memory space). |

```text
+-------------------------------------------------------+
|                       PROCESS                         |
|  +--------------+  +--------------+  +-------------+  |
|  |  Code (Text) |  |     Data     |  |    Heap     |  |  <-- Shared by all threads
|  +--------------+  +--------------+  +-------------+  |
|                                                       |
|  +-----------------------+ +-----------------------+  |
|  |       Thread 1        | |       Thread 2        |  |
|  | [PC] [Regs] [Stack]   | | [PC] [Regs] [Stack]   |  |  <-- Private per thread
|  +-----------------------+ +-----------------------+  |
+-------------------------------------------------------+
```

### Process / Job States & Transitions 🔄

```text
                      Admitted
    [ NEW ] ---------------------------> [ READY ] <-------------------+
                                           |   ^                       |
                       Scheduler Dispatch  |   | Interrupt             | I/O or Event
                                           v   | (Time Quantum)        | Completion
   [ TERMINATED ] <--------------------- [ RUNNING ]                   |
                      Exit                     |                       |
                                               | I/O or Event Wait     |
                                               v                       |
                                         [ WAITING / BLOCKED ] --------+
```
1. **New:** The process is being created.
2. **Ready:** Loaded in main memory, waiting in the Ready Queue for a CPU core.
3. **Running:** Instructions are actively being executed by the CPU.
4. **Waiting (Blocked):** Paused until an external event finishes (e.g., reading a file from disk, waiting for user input).
5. **Terminated:** Execution finished; OS reclaims its memory and resources.

### Process Control Block (PCB) 📋
The **PCB** is the OS's "ID card" data structure for every process. When a context switch occurs, the OS saves the current state into the old process's PCB and loads the next process's PCB.
* **Process ID (PID):** Unique identifier number.
* **Process State:** Ready, Running, Waiting, etc.
* **Program Counter (PC):** Memory address of the *next* instruction to execute.
* **CPU Registers:** Saved values of accumulators, index registers, and stack pointers.
* **CPU Scheduling Info:** Priority level, pointers to scheduling queues.
* **Memory Management Info:** Base/limit registers or pointer to the process's Page Table.
* **I/O Status Info:** List of open files and allocated I/O devices.

---

## 2. CPU Scheduling Algorithms ⏱️

### Key Terminology & Formulas
* **Arrival Time ($AT$):** When the process enters the Ready Queue.
* **Burst Time ($BT$):** Total CPU time the process needs to finish.
* **Completion Time ($CT$):** Exact timestamp when the process finishes execution.
* **Turnaround Time ($TAT$):** Total time spent in the system from arrival to completion:
  $$TAT = CT - AT$$
* **Waiting Time ($WT$):** Total time spent sitting idle in the Ready Queue:
  $$WT = TAT - BT$$
* **Pre-emptive vs. Non-Pre-emptive:**
  * **Non-Pre-emptive:** Once a process gets the CPU, it keeps it until it finishes or blocks for I/O.
  * **Pre-emptive:** The OS can forcibly interrupt a running process and move it back to the Ready Queue (e.g., when a higher-priority job arrives or a time slice expires).

### Overview of the 5 Algorithms
1. **FCFS (First-Come, First-Served) — Non-Pre-emptive:** Runs jobs strictly in arrival order (FIFO queue). Simple, but suffers from the **Convoy Effect** (short jobs stuck behind one massive job).
2. **SJN / SJF (Shortest Job Next) — Non-Pre-emptive:** Among available ready jobs, picks the one with the smallest Burst Time. Gives the minimum possible average waiting time for non-pre-emptive scheduling.
3. **SRT / SRTF (Shortest Remaining Time) — Pre-emptive:** The pre-emptive version of SJN. Whenever a new job arrives, if its Burst Time is shorter than the *remaining* time of the currently running job, the CPU switches immediately.
4. **Priority Scheduling — Pre-emptive or Non-Pre-emptive:** Each process is assigned a priority number (usually **lower number = higher priority**, e.g., Priority 1 beats Priority 5). Can cause **Starvation** (low-priority jobs never run), solved by **Aging** (gradually increasing priority over time).
5. **Round Robin (RR) — Pre-emptive:** Designed for time-sharing systems. Each process gets a small fixed slice of CPU time called a **Time Quantum ($q$)**. If it doesn't finish within $q$, it is pre-empted and sent to the back of the Ready Queue.

---

## 3. Practice: Gantt Charts & Calculations 📊

Let's solve **four complete scheduling problems** using the exact same dataset so you can compare how each algorithm behaves!

### Dataset

| Process | Arrival Time ($AT$) | Burst Time ($BT$) | Priority *(1 = Highest)* |
| :---: | :---: | :---: | :---: |
| **P1** | $0$ | $7$ | $3$ |
| **P2** | $2$ | $4$ | $1$ |
| **P3** | $4$ | $1$ | $4$ |
| **P4** | $5$ | $4$ | $2$ |

---

### Practice 1: FCFS (Non-Pre-emptive)
Processes run strictly in order of Arrival Time: `P1` $\rightarrow$ `P2` $\rightarrow$ `P3` $\rightarrow$ `P4`.

**Gantt Chart:**
```text
|      P1      |    P2    | P3 |    P4    |
0              7          11   12         16
```

**Calculations:**

| Process | $AT$ | $BT$ | $CT$ | $TAT = CT - AT$ | $WT = TAT - BT$ |
| :---: | :---: | :---: | :---: | :---: | :---: |
| **P1** | $0$ | $7$ | $7$ | $7 - 0 = 7$ | $7 - 7 = 0$ |
| **P2** | $2$ | $4$ | $11$ | $11 - 2 = 9$ | $9 - 4 = 5$ |
| **P3** | $4$ | $1$ | $12$ | $12 - 4 = 8$ | $8 - 1 = 7$ |
| **P4** | $5$ | $4$ | $16$ | $16 - 5 = 11$ | $11 - 4 = 7$ |

* **Average Turnaround Time:** $\frac{7 + 9 + 8 + 11}{4} = \frac{35}{4} = \mathbf{8.75\text{ ms}}$
* **Average Waiting Time:** $\frac{0 + 5 + 7 + 7}{4} = \frac{19}{4} = \mathbf{4.75\text{ ms}}$

---

### Practice 2: SJN / Shortest Job Next (Non-Pre-emptive)
* **At $t = 0$:** Only `P1` has arrived. Because SJN is non-pre-emptive, `P1` runs to completion ($0 \rightarrow 7$).
* **At $t = 7$:** `P2` ($BT=4$), `P3` ($BT=1$), and `P4` ($BT=4$) are all in the Ready Queue. Shortest is `P3` ($BT=1$), so `P3` runs ($7 \rightarrow 8$).
* **At $t = 8$:** `P2` and `P4` tie with $BT=4$. Tie-breaker uses FCFS (`P2` arrived earlier), so `P2` runs ($8 \rightarrow 12$), then `P4` ($12 \rightarrow 16$).

**Gantt Chart:**
```text
|      P1      | P3 |    P2    |    P4    |
0              7    8          12         16
```

**Calculations:**

| Process | $AT$ | $BT$ | $CT$ | $TAT = CT - AT$ | $WT = TAT - BT$ |
| :---: | :---: | :---: | :---: | :---: | :---: |
| **P1** | $0$ | $7$ | $7$ | $7 - 0 = 7$ | $7 - 7 = 0$ |
| **P2** | $2$ | $4$ | $12$ | $12 - 2 = 10$ | $10 - 4 = 6$ |
| **P3** | $4$ | $1$ | $8$ | $8 - 4 = 4$ | $4 - 1 = 3$ |
| **P4** | $5$ | $4$ | $16$ | $16 - 5 = 11$ | $11 - 4 = 7$ |

* **Average Turnaround Time:** $\frac{7 + 10 + 4 + 11}{4} = \frac{32}{4} = \mathbf{8.00\text{ ms}}$
* **Average Waiting Time:** $\frac{0 + 6 + 3 + 7}{4} = \frac{16}{4} = \mathbf{4.00\text{ ms}}$

---

### Practice 3: SRT / Shortest Remaining Time (Pre-emptive)
* **$t = 0 \rightarrow 2$:** `P1` starts ($7$ remaining). At $t = 2$, `P2` arrives with $BT = 4$. Since $4 < 5$ (`P1`'s remaining time), **`P2` pre-empts `P1`**.
* **$t = 2 \rightarrow 4$:** `P2` runs for $2\text{ ms}$ ($2$ remaining). At $t = 4$, `P3` arrives with $BT = 1$. Since $1 < 2$, **`P3` pre-empts `P2`**.
* **$t = 4 \rightarrow 5$:** `P3` finishes ($1\text{ ms}$). At $t = 5$, `P4` arrives ($BT = 4$). Ready jobs: `P2` ($2$ left), `P4` ($4$ left), `P1` ($5$ left). `P2` is shortest!
* **$t = 5 \rightarrow 7$:** `P2` finishes its remaining $2\text{ ms}$.
* **$t = 7 \rightarrow 11$:** `P4` ($4$ left) runs and finishes before `P1` ($5$ left).
* **$t = 11 \rightarrow 16$:** `P1` finally finishes its remaining $5\text{ ms}$.

**Gantt Chart:**
```text
|  P1  |  P2  | P3 |  P2  |    P4    |     P1     |
0      2      4    5      7          11           16
```

**Calculations:**

| Process | $AT$ | $BT$ | $CT$ | $TAT = CT - AT$ | $WT = TAT - BT$ |
| :---: | :---: | :---: | :---: | :---: | :---: |
| **P1** | $0$ | $7$ | $16$ | $16 - 0 = 16$ | $16 - 7 = 9$ |
| **P2** | $2$ | $4$ | $7$ | $7 - 2 = 5$ | $5 - 4 = 1$ |
| **P3** | $4$ | $1$ | $5$ | $5 - 4 = 1$ | $1 - 1 = 0$ |
| **P4** | $5$ | $4$ | $11$ | $11 - 5 = 6$ | $6 - 4 = 2$ |

* **Average Turnaround Time:** $\frac{16 + 5 + 1 + 6}{4} = \frac{28}{4} = \mathbf{7.00\text{ ms}}$
* **Average Waiting Time:** $\frac{9 + 1 + 0 + 2}{4} = \frac{12}{4} = \mathbf{3.00\text{ ms}}$

---

### Practice 4: Round Robin with Time Quantum $q = 3$ (Pre-emptive)
*Tip: Always track the Ready Queue carefully! When a process's time slice ends at the exact same timestamp a new process arrives, standard convention puts the newly arrived process into the queue right before the pre-empted process (or check your lecturer's specific tie-breaking rule—below follows standard arrival-first order).*

* **$t = 0 \rightarrow 3$:** `P1` runs for $3\text{ ms}$ ($4$ left). Meanwhile, `P2` arrived at $t = 2$. Ready Queue: `[P2, P1]`.
* **$t = 3 \rightarrow 6$:** `P2` runs for $3\text{ ms}$ ($1$ left). Meanwhile, `P3` arrived at $t = 4$ and `P4` arrived at $t = 5$. Ready Queue: `[P1, P3, P4, P2]`.
* **$t = 6 \rightarrow 9$:** `P1` runs for $3\text{ ms}$ ($1$ left). Ready Queue: `[P3, P4, P2, P1]`.
* **$t = 9 \rightarrow 10$:** `P3` needs only $1\text{ ms}$, so it finishes early at $t = 10$! Ready Queue: `[P4, P2, P1]`.
* **$t = 10 \rightarrow 13$:** `P4` runs for $3\text{ ms}$ ($1$ left). Ready Queue: `[P2, P1, P4]`.
* **$t = 13 \rightarrow 14$:** `P2` runs for its final $1\text{ ms}$ and finishes at $t = 14$.
* **$t = 14 \rightarrow 15$:** `P1` runs for its final $1\text{ ms}$ and finishes at $t = 15$.
* **$t = 15 \rightarrow 16$:** `P4` runs for its final $1\text{ ms}$ and finishes at $t = 16$.

**Gantt Chart:**
```text
|   P1   |   P2   |   P1   | P3 |   P4   | P2 | P1 | P4 |
0        3        6        9    10       13   14   15   16
```

**Calculations:**

| Process | $AT$ | $BT$ | $CT$ | $TAT = CT - AT$ | $WT = TAT - BT$ |
| :---: | :---: | :---: | :---: | :---: | :---: |
| **P1** | $0$ | $7$ | $15$ | $15 - 0 = 15$ | $15 - 7 = 8$ |
| **P2** | $2$ | $4$ | $14$ | $14 - 2 = 12$ | $12 - 4 = 8$ |
| **P3** | $4$ | $1$ | $10$ | $10 - 4 = 6$ | $6 - 1 = 5$ |
| **P4** | $5$ | $4$ | $16$ | $16 - 5 = 11$ | $11 - 4 = 7$ |

* **Average Turnaround Time:** $\frac{15 + 12 + 6 + 11}{4} = \frac{44}{4} = \mathbf{11.00\text{ ms}}$
* **Average Waiting Time:** $\frac{8 + 8 + 5 + 7}{4} = \frac{28}{4} = \mathbf{7.00\text{ ms}}$

*(Self-Check Challenge: Try solving **Pre-emptive Priority** on this exact dataset! Hint: `P1` runs $0 \rightarrow 2$, gets pre-empted by `P2` [Priority 1] from $2 \rightarrow 6$, then `P4` [Priority 2] runs $6 \rightarrow 10$, then `P1` [Priority 3] finishes $10 \rightarrow 15$, and `P3` [Priority 4] finishes $15 \rightarrow 16$.)*