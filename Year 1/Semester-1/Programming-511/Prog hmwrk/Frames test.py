Frame_Type = input("What Type of Frame would you like? ")
# Codes for all possibilities of a regular frame
if Frame_Type == 'Regular':

    Width_inch = float(input("How many inches should the width of your Picture Frame be? "))
    Length_inch = float(input("How many inches should the length of your Picture Frame be? "))

    price_of_regularframe = 0.15 * (Width_inch * 2) * (Length_inch * 2)

    Frame_Color = input("What color would You Like on your Frame? ")
    if Frame_Color == "White":
        price_of_color = 0

        Frame_Cover = input("Would you like 'Cardboard' or 'Glass' on your Frame? ")
        if Frame_Cover == "Cardboard":
            price_of_cover = 0.02 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)

        elif Frame_Cover == "Glass":
            price_of_cover = 0.07 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
    else:
        price_of_color = 0.10 * (Width_inch * 2) * (Length_inch * 2)

        Frame_Cover = input("Would you like 'Cardboard' or 'Glass' on your Frame? ")
        if Frame_Cover == "Cardboard":
            price_of_cover = 0.02 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
        elif Frame_Cover == "Glass":
            price_of_cover = 0.07 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
                
# Codes for all posibilities of a Fancy Frame
elif Frame_Type == 'Fancy':

    Width_inch = float(input("How many inches should the width of your Picture Frame be? "))
    Length_inch = float(input("How many inches should the length of your Picture Frame be? "))

    price_of_regularframe = 0.15 * (Width_inch * 2) * (Length_inch * 2)

    Frame_Color = input("What color would You Like on your Frame? ")
    if Frame_Color == "White":
        price_of_color = 0

        Frame_Cover = input("Would you like 'Cardboard' or 'Glass' on your Frame? ")
        if Frame_Cover == "Cardboard":
            price_of_cover = 0.02 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)

        elif Frame_Cover == "Glass":
            price_of_cover = 0.07 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)

            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)

    else:
        price_of_color = 0.10 * (Width_inch * 2) * (Length_inch * 2)

        Frame_Cover = input("Would you like 'Cardboard' or 'Glass' on your Frame? ")
        if Frame_Cover == "Cardboard":
            price_of_cover = 0.02 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)

        elif Frame_Cover == "Glass":
            price_of_cover = 0.07 * Length_inch * Width_inch

            Frame_Crown = input("Would you like crowns on your frame? ")
            if Frame_Crown == "No":
                price_of_crowns = 0

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)
            elif Frame_Crown == "Yes":
                number_of_crowns = int(input("How many crowns would you like? "))
                price_of_crowns = 0.35 * number_of_crowns

                print("The cost of Your picture frame is: ", price_of_regularframe + price_of_color + price_of_cover + price_of_crowns)