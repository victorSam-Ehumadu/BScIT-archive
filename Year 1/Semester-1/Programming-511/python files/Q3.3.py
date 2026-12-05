# Steps for printing the pyramid

# Visualization for pyramid 1                        range(r,h)
#   1 2 3 4 5 
# 1 * * * * *
# 2 * * * * 
# 3 * * *
# 4 * *
# 5 *

# Visualization for pyramid 2                        range(r)
#   1 2 3 4 
# 1       *
# 2     * *
# 3   * * *
# 4 * * * *

# Visualization for pyramid 3                        range(r + 1)
#   1 2 3 4 5
# 1 *
# 2 * *
# 3 * * *
# 4 * * * *
# 5 * * * * *

# Endgoal:
#   1 2 3 4 5 6 7 8 9
# 1         *
# 2       * * *
# 3     * * * * *
# 4   * * * * * * *
# 5 * * * * * * * * *

h = int(input("Enter Height of Pyramid :"))             # r for rows and c for columns
for r in range(h):                            
    for c in range(r,h):                    
        print(" ", end=" ")    # Prints triangle 1; a h by h 'space' triangle
    for c in range(r):         
        print("*", end=" ")   # Prints triangle 2; a h-1 by h-1 'star' triangle
    for c in range(r+1):       
        print("*", end=" ")    # Prints triangle 3; a h by h 'star' triangle  
    
    print()