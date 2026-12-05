def draw_house():
    width = 10  # Width of the house
    height = 6  # Height of the house
      
    # Roof
    i = 0
    while i < height:
        print(" " * (height - i) + "*" * (2 * i + 1))
        i += 1

    # Walls
    i = 0
    while i < height:
        print(" " * 1 + "|" + " " * (width - 1) + "|")
        i += 1

    # Base
    print(" " * 1 + "-" + "-" * (width - 1) + "-")

# Call the function to draw the house
draw_house()