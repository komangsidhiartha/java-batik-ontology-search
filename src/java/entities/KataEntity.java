/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package entities;

/**
 *
 * @author sidhi
 */
public class KataEntity 
{
    private String value;
    private boolean existInOntology;

    public KataEntity() 
    {
    }

    public String getValue() 
    {
        return value;
    }

    public void setValue(String value) 
    {
        this.value = value;
    }

    public boolean isExistInOntology() 
    {
        return existInOntology;
    }

    public void setExistInOntology(boolean existInOntology) 
    {
        this.existInOntology = existInOntology;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof KataEntity)
        {
            return ((KataEntity) o).value.equals(value);
        }
        
        return false;
    }

    @Override
    public String toString() {
        return value; //To change body of generated methods, choose Tools | Templates.
    }
    
    
}
