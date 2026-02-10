package cl.k12.core.components;

import org.apache.tapestry5.annotations.Parameter;

public class Count {

    @Parameter
    private int start = 1;

    @Parameter(required = true)
    private int end;
    
    @Parameter(value="false")
    private boolean inclusive;

    @Parameter
    private int value;

    private boolean increment;

    boolean setupRender()
    {
        value = start;

        increment = start < end;
        
        if(!inclusive && start == end) return false;
        
        return true;
    }

    boolean afterRender()
    {
        if (increment)
        {
            int newValue = value + 1;

            if (newValue < end || (inclusive && newValue <= end))
            {
                value = newValue;
                return false; 
            }
        }
        else
        {
            int newValue = value - 1;

            if (newValue > end || (inclusive && newValue >= end))
            {
                value = newValue;
                return false; 
            }
        }

        return true;
    }
}