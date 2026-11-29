begin
    for v in (select view_name from user_views) loop
        execute immediate 'drop view "' || v.view_name || '"';
    end loop;

    for t in (select table_name from user_tables) loop
        execute immediate 'drop table "' || t.table_name || '" cascade constraints purge';
    end loop;

    for s in (select sequence_name from user_sequences) loop
        execute immediate 'drop sequence "' || s.sequence_name || '"';
    end loop;
end;
/