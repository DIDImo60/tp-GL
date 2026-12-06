package decorator;

public abstract class ServiceDecorator implements StudentService {
    
    protected final StudentService wrappedService;

    public ServiceDecorator(StudentService wrappedService){
        this.wrappedService = wrappedService;
    }

    @Override 
    public String getDescription(){
        return wrappedService.getDescription();
    }


}
