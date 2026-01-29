package com.example.finalprojecttodo;

import java.time.LocalDate;
import java.util.ArrayList;

public class Sorting {

    public Sorting(){

    }

    public ArrayList<Task> sortByName(ArrayList<Task> tasks, String search){
        ArrayList<Task> newOrder = new ArrayList<>();
        for(int i = 0; i < tasks.size(); i++){
            if(tasks.get(i).getDescription().contains(search) || (tasks.get(i).getTag() != null && tasks.get(i).getTag().contains(search))){
                newOrder.add(tasks.get(i));
            }
        }

        return newOrder;
    }

    public void sortByDeadline(ArrayList<Task> tasks){
        for (int i = 0; i < tasks.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < tasks.size(); j++) {
                LocalDate dateOne = tasks.get(j).getDeadline();
                LocalDate dateTwo = tasks.get(minIndex).getDeadline();

                if (dateOne != null && (dateTwo == null || dateOne.isBefore(dateTwo))) {
                    minIndex = j;
                }
            }

                Task temp = tasks.get(i);
                tasks.set(i, tasks.get(minIndex));
                tasks.set(minIndex, temp);

            // if date one is before date two, set index to j,
            // then set i to j, and j to i

        }
    }

}
