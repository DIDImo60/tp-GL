package composite;

import java.util.ArrayList;
import java.util.List;

public class AcademicUnit implements UniversityComponent {

    private final String type;
    private final String name;
    private final List<UniversityComponent> children = new ArrayList<>();

    public AcademicUnit(String type, String name){
        this.type = type;
        this.name = name;
    }

    public void Add(UniversityComponent component){
        children.add(component);
    }

    public void Remove(UniversityComponent component){
        children.remove(component);
    }

    @Override 
    public String getName(){
        return type + ":" + name;
    }
    
    @Override 
    public int getAccountCount(){
        int total = 0;
        for(UniversityComponent child : children){
            total += child.getAccountCount();
        }
        return total;
    }
}
