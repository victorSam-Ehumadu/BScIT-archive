# ##
# # #
# #  #
# #   #
# #    #
# #     #


for row in range(0,6):
    for col in range(0,7):
        if (col==0) or (row+1==col and col>=0 and col<=6):
            print("*",end="")
        else:
            print(end=" ")
    print()