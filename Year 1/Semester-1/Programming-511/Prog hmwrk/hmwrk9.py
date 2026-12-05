# Explain and give an example of the different boolean operators.
# Print the pattern below using a while loop. diamond with the most being 5.
# write an infinite loops.


# 1. are operators that make equations more precise. AND returns true if both values are true, OR returns true if one of the values are true, NOT returns true if its false or false if its true. 

#2
s=2             # s represents spaces
i=1            # i represents stars
while s>=1 and i<=3:                
    print(' '*s+str('*'*i))
    s-=1
    i+=2
while s<=2 and i>=1:
    print(' '*s+str('*'*i))
    s+=1
    i-=2
