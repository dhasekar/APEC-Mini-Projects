def is_safe(n, m, alloc, max_m, avail):
    need = [[max_m[i][j] - alloc[i][j] for j in range(m)] for i in range(n)]
    work = avail[:]
    finish = [False] * n
    seq = []
    while len(seq) < n:
        found = False
        for i in range(n):
            if not finish[i] and all(need[i][j] <= work[j] for j in range(m)):
                for j in range(m):
                    work[j] += alloc[i][j]
                finish[i] = True
                seq.append(f"P{i}")
                found = True
        if not found:
            return False, []
    return True, seq

def request_resources(pid, req, n, m, alloc, max_m, avail):
    need = [[max_m[i][j] - alloc[i][j] for j in range(m)] for i in range(n)]
    if any(req[j] > need[pid][j] for j in range(m)):
        return False, "Error: Process exceeded maximum claim."
    if any(req[j] > avail[j] for j in range(m)):
        return False, "Process must wait: Resources unavailable."
    avail_t = [avail[j] - req[j] for j in range(m)]
    alloc_t = [row[:] for row in alloc]
    for j in range(m):
        alloc_t[pid][j] += req[j]
    safe, seq = is_safe(n, m, alloc_t, max_m, avail_t)
    if safe:
        return True, f"Request Granted! Safe Sequence: {' -> '.join(seq)}"
    return False, "Request Denied (Unsafe State): Rolled back."

if __name__ == "__main__":
    n, m = 5, 3
    alloc = [[0,1,0], [2,0,0], [3,0,2], [2,1,1], [0,0,2]]
    max_m = [[7,5,3], [3,2,2], [9,0,2], [2,2,2], [4,3,3]]
    avail = [3,3,2]
    safe, seq = is_safe(n, m, alloc, max_m, avail)
    print("=== BANKER'S ALGORITHM SIMULATOR (CS25C11) ===")
    print("Initial Safe State:", safe, "| Sequence:", " -> ".join(seq))
    granted, msg = request_resources(1, [1, 0, 2], n, m, alloc, max_m, avail)
    print("P1 Request [1,0,2]:", msg)
