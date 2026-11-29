import heapq

class CampusRouteFinder:
    def __init__(self):
        self.graph = {}

    def add_path(self, src, dest, distance):
        if distance <= 0:
            raise ValueError("Distance in meters must be greater than zero.")
        self.graph.setdefault(src, []).append((dest, distance))
        self.graph.setdefault(dest, []).append((src, distance))

    def find_shortest_path(self, start, end):
        if start not in self.graph or end not in self.graph:
            return [], float('inf')
        if start == end:
            return [start], 0
        pq = [(0, start)]
        distances = {node: float('inf') for node in self.graph}
        distances[start] = 0
        previous = {node: None for node in self.graph}
        while pq:
            curr_dist, curr_node = heapq.heappop(pq)
            if curr_node == end:
                break
            if curr_dist > distances[curr_node]:
                continue
            for neighbor, weight in self.graph[curr_node]:
                new_dist = curr_dist + weight
                if new_dist < distances[neighbor]:
                    distances[neighbor] = new_dist
                    previous[neighbor] = curr_node
                    heapq.heappush(pq, (new_dist, neighbor))
        path = []
        curr = end
        while curr is not None:
            path.append(curr)
            curr = previous[curr]
        path.reverse()
        return (path if path[0] == start else []), distances[end]

def build_apec_campus():
    campus = CampusRouteFinder()
    walkways = [
        ("Main Gate", "Admin Block", 120),
        ("Main Gate", "Canteen", 240),
        ("Admin Block", "Central Library", 140),
        ("Admin Block", "AI & ML Dept", 180),
        ("Canteen", "Central Library", 110),
        ("Central Library", "AI & ML Dept", 90),
        ("AI & ML Dept", "Auditorium", 130),
        ("Canteen", "Hostel Block", 280),
        ("Auditorium", "Playground", 170),
    ]
    for u, v, w in walkways:
        campus.add_path(u, v, w)
    return campus

if __name__ == "__main__":
    campus = build_apec_campus()
    while True:
        print("\n=== APEC CAMPUS ROUTE FINDER (CS25C08) ===")
        print("1. View Landmarks  2. Find Shortest Route  3. Add Pathway  4. Exit")
        ch = input("Select Option (1-4): ").strip()
        if ch == "1":
            for k, v in campus.graph.items():
                print(f"{k}: {v}")
        elif ch == "2":
            s = input("Start: ").strip()
            e = input("Destination: ").strip()
            route, d = campus.find_shortest_path(s, e)
            print("Route:", " -> ".join(route), f"({d} m)") if route else print("No path found.")
        elif ch == "3":
            u = input("From: ").strip()
            v = input("To: ").strip()
            w = int(input("Distance (m): "))
            campus.add_path(u, v, w)
            print("Walkway added!")
        elif ch == "4":
            break
