print("====GROCERY COST COMPARISON TOOL====")

 #gets values for cost of food items and family members
rice_price = 12            
milk_price = 4             
fruit_price = 9   

baskets = 2      
family_members = 4  

#calculates cast of food per person
cost_per_person = ((rice_price + milk_price + fruit_price) * baskets) // family_members
print ("cost of groceries per person is", cost_per_person, "\n")

#asks for input of total items and people
total_items = int(input("how many items are there : "))
people = int(input("how may people are there : "))

#checks if the items can be equally distributed to all the people
if total_items <= 0 or people <= 0:
    print("invalid input")
elif total_items < people:
    print("there are more people than we have items for")
elif total_items % people == 0:
    print(total_items, " items divide equally among", people, "people")
else:
    print(total_items, " items cannot be divided among", people, "people", "and there will be", total_items % people, "leftovers")

#compares weekly average to the average of 3 stores
weekly_avg = 72.5      
a_avg = 70       
b_avg = 75       
c_avg = 80       

if weekly_avg > a_avg and weekly_avg > b_avg and weekly_avg > c_avg:
    verdict = "more expensive than all 3 stores"
elif weekly_avg < a_avg and weekly_avg < b_avg and weekly_avg < c_avg:
    verdict = "cheaper than all 3 stores"
else:
    verdict = "somewhere in between of the 3 stores"

#prints the final summary
print("\n====SUMMARY====")                                  
print("Cost per person this week:", cost_per_person)         
print("Weekly average           :", weekly_avg)          
print("Verdict                  :", verdict) 