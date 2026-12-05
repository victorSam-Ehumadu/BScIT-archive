def pascals_triangle(n):
    for i in range(n):
        coefficient=1
        for j in range(1, n-i +1):
            print(" ", end=" ")
        for k in range(0, i+1):
            print(" ", coefficient, sep=" ", end=" ")
            coefficient=coefficient*(i-k)//(k+1)
        print()
pascals_triangle(5)