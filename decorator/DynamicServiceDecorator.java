package decorator;

public class DynamicServiceDecorator extends ServiceDecorator {
    private final String serviceName;

    public DynamicServiceDecorator(StudentService wrappedService, String serviceName){
        super(wrappedService);
        this.serviceName = serviceName;
    }

    @Override 
    public String getDescription(){
        return super.getDescription() + "+ [" + serviceName + "]";
    }
    
}
