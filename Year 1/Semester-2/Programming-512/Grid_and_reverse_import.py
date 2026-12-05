from tkinter import*

master = Tk()

Label(master, text = "First Name", bg = "orangered").grid(row = 0)
Label(master, text = "Last Name", bg = "blue").grid(row = 1)
Label(master, text = "Favourite Movie", bg = "yellow").grid(row = 2)
Label(master, text = "Favourite Food ", bg = "green").grid(row = 3)
Label(master, text = "Favourite Hobby", bg = "cyan").grid(row = 4)
Button(master, text = "Submit", bg = "violet").grid(row = 5)

e1 = Entry(master).grid(row = 0, column = 1)
e2 = Entry(master).grid(row = 1, column = 1)
e3 = Entry(master).grid(row = 2, column = 1)
e4 = Entry(master).grid(row = 3, column = 1)
e5 = Entry(master).grid(row = 4, column = 1)

mainloop()