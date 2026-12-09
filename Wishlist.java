package model;

import java.util.ArrayList;

public class Wishlist {
    private ArrayList<model.Record> records;

    public Wishlist(){
        records = new ArrayList<Record>();
    }

    public model.Record findSameVinyl(model.Record other){
        for(int i=0; i<records.size(); i++){
            if(records.get(i).isSameVinyl(other)){
                return records.get(i);
            }
        }
        return null;
    }

    public void addRecord(model.Record record){
        if(record == null)
        {
            throw new IllegalArgumentException("model.Record is missing");
        }
        if(findSameVinyl(record) != null){
            throw new IllegalStateException("This record is already in the wishlist.");
        }
        records.add(record);
    }

    public void removeRecord(model.Record record){
        records.remove(record);
    }

    public model.Record getRecord(int index){
        return records.get(index);
    }

    public ArrayList<model.Record> getAllRecords(){
        return records;
    }

    public int size(){
        return records.size();
    }

    // The same search as the collection, but only over the wishlist.
    public ArrayList<model.Record> search(String field, String text){
        ArrayList<model.Record> results = new ArrayList<>();
        String searchText = text == null ? "" : text.toLowerCase().trim();

        for(model.Record record : records){
            if(RecordList.matches(record, field, searchText)){
                results.add(record);
            }
        }

        return results;
    }

    public String toString(){
        return records.toString();
    }
}
