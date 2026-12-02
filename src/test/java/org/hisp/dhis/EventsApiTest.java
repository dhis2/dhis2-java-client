/*
 * Copyright (c) 2004-2024, University of Oslo
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 * Redistributions of source code must retain the above copyright notice, this
 * list of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice,
 * this list of conditions and the following disclaimer in the documentation
 * and/or other materials provided with the distribution.
 * Neither the name of the HISP project nor the names of its contributors may
 * be used to endorse or promote products derived from this software without
 * specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package org.hisp.dhis;

import static org.hisp.dhis.support.Assertions.assertNotEmpty;
import static org.hisp.dhis.support.Assertions.assertSize;
import static org.hisp.dhis.util.CollectionUtils.list;
import static org.hisp.dhis.util.DateTimeUtils.toDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import java.util.List;
import org.hisp.dhis.model.Note;
import org.hisp.dhis.model.event.Event;
import org.hisp.dhis.model.event.EventDataValue;
import org.hisp.dhis.model.event.Events;
import org.hisp.dhis.model.event.EventsResult;
import org.hisp.dhis.query.Filter;
import org.hisp.dhis.query.Order;
import org.hisp.dhis.query.Paging;
import org.hisp.dhis.query.event.EventQuery;
import org.hisp.dhis.response.Dhis2ClientException;
import org.hisp.dhis.response.Status;
import org.hisp.dhis.response.event.ErrorReport;
import org.hisp.dhis.response.event.EventResponse;
import org.hisp.dhis.support.TestTags;
import org.hisp.dhis.util.DateTimeUtils;
import org.hisp.dhis.util.UidUtils;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag(TestTags.INTEGRATION)
class EventsApiTest {
  @Test
  void testSaveGetRemoveEvents() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);

    String uidA = UidUtils.generateUid();
    String uidB = UidUtils.generateUid();
    String uidNoteA = UidUtils.generateUid();

    List<EventDataValue> dvA =
        list(
            new EventDataValue("oZg33kd9taw", "Male"),
            new EventDataValue("qrur9Dvnyt5", "45"),
            new EventDataValue("GieVkTxp4HH", "143"),
            new EventDataValue("vV9UWAZohSf", "43"),
            new EventDataValue("eMyVanycQSC", "2021-07-02"),
            new EventDataValue("msodh3rEMJa", "2021-08-05"),
            new EventDataValue("K6uUAvq500H", "A010"),
            new EventDataValue("fWIAEtYVEGk", "MODDISCH"));

    Event evA = new Event(uidA);
    evA.setProgram("eBAyeGv0exc");
    evA.setProgramStage("Zj7UnCAulEk");
    evA.setOrgUnit("DiszpKrYNg8");
    evA.setOccurredAt(toDate(2021, 7, 12));
    evA.setPointGeometry(18.066, 59.333);
    evA.setDataValues(dvA);
    Note note = new Note();
    note.setNote(uidNoteA);
    note.setValue("Event note");
    note.setStoredBy("system");
    evA.setNotes(List.of(note));

    List<EventDataValue> dvB =
        list(
            new EventDataValue("oZg33kd9taw", "Female"),
            new EventDataValue("qrur9Dvnyt5", "41"),
            new EventDataValue("GieVkTxp4HH", "157"),
            new EventDataValue("vV9UWAZohSf", "36"),
            new EventDataValue("eMyVanycQSC", "2021-05-06"),
            new EventDataValue("msodh3rEMJa", "2021-06-08"),
            new EventDataValue("K6uUAvq500H", "A011"),
            new EventDataValue("fWIAEtYVEGk", "MODDISCH"));

    Event evB = new Event(uidB);
    evB.setProgram("eBAyeGv0exc");
    evB.setProgramStage("Zj7UnCAulEk");
    evB.setOrgUnit("DiszpKrYNg8");
    evB.setOccurredAt(toDate(2021, 7, 14));
    evB.setPointGeometry(24.946, 60.192);
    evB.setDataValues(dvB);

    Events events = new Events(list(evA, evB));

    EventResponse response = dhis2.saveEvents(events);

    assertNotNull(response);
    assertTrue(response.isStatusOk());
    assertFalse(response.hasErrorReports());
    assertEquals(Status.OK, response.getStatus(), response.toString());
    assertEquals(2, response.getStats().getCreated());
    assertEquals(0, response.getStats().getUpdated());
    assertEquals(0, response.getStats().getIgnored());
    assertEquals(0, response.getStats().getDeleted());

    evA = dhis2.getEvent(uidA);

    assertNotNull(evA);
    assertEquals("eBAyeGv0exc", evA.getProgram());
    assertEquals("DiszpKrYNg8", evA.getOrgUnit());
    assertNotNull(evA.getGeometry());
    assertNotEmpty(evA.getNotes());
    Note noteA = evA.getNotes().get(0);
    assertEquals(uidNoteA, noteA.getNote());
    assertEquals(note.getValue(), noteA.getValue());
    assertEquals(note.getStoredBy(), noteA.getStoredBy());

    evB = dhis2.getEvent(uidB);

    assertNotNull(evB);
    assertEquals("eBAyeGv0exc", evB.getProgram());
    assertEquals("DiszpKrYNg8", evB.getOrgUnit());
    assertNotNull(evB.getGeometry());

    response = dhis2.removeEvent(evA);

    assertNotNull(response);
    assertEquals(Status.OK, response.getStatus(), response.toString());
    assertEquals(0, response.getStats().getCreated());
    assertEquals(0, response.getStats().getUpdated());
    assertEquals(0, response.getStats().getIgnored());
    assertEquals(1, response.getStats().getDeleted());

    response = dhis2.removeEvent(evB);

    assertNotNull(response);
    assertEquals(Status.OK, response.getStatus(), response.toString());
    assertEquals(0, response.getStats().getCreated());
    assertEquals(0, response.getStats().getUpdated());
    assertEquals(0, response.getStats().getIgnored());
    assertEquals(1, response.getStats().getDeleted());
  }

  @Test
  void testRemoveEvents() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);

    String uidA = UidUtils.generateUid();
    String uidB = UidUtils.generateUid();

    List<EventDataValue> dvA =
        list(
            new EventDataValue("oZg33kd9taw", "Male"),
            new EventDataValue("qrur9Dvnyt5", "45"),
            new EventDataValue("GieVkTxp4HH", "143"),
            new EventDataValue("vV9UWAZohSf", "43"),
            new EventDataValue("eMyVanycQSC", "2021-07-02"),
            new EventDataValue("msodh3rEMJa", "2021-08-05"),
            new EventDataValue("K6uUAvq500H", "A010"),
            new EventDataValue("fWIAEtYVEGk", "MODDISCH"));

    Event evA = new Event(uidA);
    evA.setProgram("eBAyeGv0exc");
    evA.setProgramStage("Zj7UnCAulEk");
    evA.setOrgUnit("DiszpKrYNg8");
    evA.setOccurredAt(toDate(2021, 7, 12));
    evA.setPointGeometry(18.066, 59.333);
    evA.setDataValues(dvA);

    List<EventDataValue> dvB =
        list(
            new EventDataValue("oZg33kd9taw", "Female"),
            new EventDataValue("qrur9Dvnyt5", "41"),
            new EventDataValue("GieVkTxp4HH", "157"),
            new EventDataValue("vV9UWAZohSf", "36"),
            new EventDataValue("eMyVanycQSC", "2021-05-06"),
            new EventDataValue("msodh3rEMJa", "2021-06-08"),
            new EventDataValue("K6uUAvq500H", "A011"),
            new EventDataValue("fWIAEtYVEGk", "MODDISCH"));

    Event evB = new Event(uidB);
    evB.setProgram("eBAyeGv0exc");
    evB.setProgramStage("Zj7UnCAulEk");
    evB.setOrgUnit("DiszpKrYNg8");
    evB.setOccurredAt(toDate(2021, 7, 14));
    evB.setPointGeometry(24.946, 60.192);
    evB.setDataValues(dvB);

    Events events = new Events(list(evA, evB));

    EventResponse response = dhis2.saveEvents(events);

    assertNotNull(response);
    assertEquals(Status.OK, response.getStatus(), response.toString());
    assertEquals(2, response.getStats().getCreated());

    assertNotNull(dhis2.getEvent(evA.getId()));
    assertNotNull(dhis2.getEvent(evB.getId()));

    response = dhis2.removeEvents(events);

    assertNotNull(response);
    assertEquals(Status.OK, response.getStatus(), response.toString());
    assertEquals(0, response.getStats().getCreated());
    assertEquals(0, response.getStats().getUpdated());
    assertEquals(0, response.getStats().getIgnored());
    assertEquals(2, response.getStats().getDeleted());

    assertEquals(
        404,
        assertThrows(Dhis2ClientException.class, () -> dhis2.getEvent(evA.getId()))
            .getStatusCode());
    assertEquals(
        404,
        assertThrows(Dhis2ClientException.class, () -> dhis2.getEvent(evB.getId()))
            .getStatusCode());
  }

  @Test
  void testSaveEventsMissingOccurredAt() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);

    List<EventDataValue> dvA =
        list(
            new EventDataValue("oZg33kd9taw", "Male"),
            new EventDataValue("qrur9Dvnyt5", "45"),
            new EventDataValue("GieVkTxp4HH", "143"),
            new EventDataValue("vV9UWAZohSf", "43"),
            new EventDataValue("eMyVanycQSC", "2021-07-02"),
            new EventDataValue("msodh3rEMJa", "2021-08-05"),
            new EventDataValue("K6uUAvq500H", "A010"),
            new EventDataValue("fWIAEtYVEGk", "MODDISCH"));

    Event evA = new Event(UidUtils.generateUid());
    evA.setProgram("eBAyeGv0exc");
    evA.setProgramStage("Zj7UnCAulEk");
    evA.setOrgUnit("DiszpKrYNg8");
    evA.setOccurredAt(null);
    evA.setDataValues(dvA);

    Events events = new Events(list(evA));

    EventResponse response = dhis2.saveEvents(events);

    assertNotNull(response);
    assertFalse(response.isStatusOk());
    assertTrue(response.hasErrorReports());
    assertEquals(Status.ERROR, response.getStatus(), response.toString());
    assertEquals(1, response.getStats().getIgnored());
    assertSize(1, response.getValidationReport().getErrorReports());

    ErrorReport errorReport = response.getValidationReport().getErrorReports().get(0);
    assertEquals("E1031", errorReport.getErrorCode());
  }

  @Test
  void testGetEvents() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);

    EventQuery query =
        EventQuery.instance().setProgram("eBAyeGv0exc").setProgramStage("Zj7UnCAulEk");

    EventsResult events = dhis2.getEvents(query);

    assertNotNull(events);
    assertNotNull(events.getEvents());
    assertSize(50, events.getEvents());

    Event event = events.getEvents().get(0);

    assertNotNull(event.getId());
    assertNotNull(event.getProgram());
    assertNotNull(event.getProgramStage());
    assertNotNull(event.getOrgUnit());
    assertNotNull(event.getStatus());
  }

  @Test
  void testGetEventsWithFilter() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);

    EventQuery query =
        EventQuery.instance()
            .setProgram("eBAyeGv0exc")
            .setProgramStage("Zj7UnCAulEk")
            .setFilters(List.of(Filter.eq("oZg33kd9taw", "Female")));

    EventsResult events = dhis2.getEvents(query);

    assertNotNull(events);
    assertNotNull(events.getEvents());
    assertSize(50, events.getEvents());

    Event event = events.getEvents().get(0);

    assertNotNull(event.getId());
    assertNotNull(event.getProgram());
    assertNotNull(event.getProgramStage());
    assertNotNull(event.getOrgUnit());
    assertNotNull(event.getStatus());

    for (Event ev : events.getEvents()) {
      assertEquals("Female", ev.getDataValue("oZg33kd9taw"));
    }
  }

  @Test
  void testGetEventsWithOrder() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);
    List<Order> order = List.of(Order.asc("oZg33kd9taw"), Order.desc("qrur9Dvnyt5"));
    EventQuery query =
        EventQuery.instance()
            .setProgram("eBAyeGv0exc")
            .setOrder(order)
            .setPaging(new Paging(1, 10));

    EventsResult events = dhis2.getEvents(query);

    assertNotNull(events);
    assertNotNull(events.getEvents());
    assertSize(10, events.getEvents());

    Event firstEvent = events.getEvents().get(0);
    int firstValue = Integer.parseInt(firstEvent.getDataValue("qrur9Dvnyt5"));

    Event lastEvent = events.getEvents().get(9);
    int lastValue = Integer.parseInt(lastEvent.getDataValue("qrur9Dvnyt5"));

    // Check desc value for 'qrur9Dvnyt5' value
    assertTrue(firstValue > lastValue);

    // Check asc 'Female' first than 'Male'
    for (Event ev : events.getEvents()) {
      assertEquals("Female", ev.getDataValue("oZg33kd9taw"));
    }
  }

  @Test
  void testGetEventsOccurredAfter() {
    Dhis2 dhis2 = new Dhis2(TestFixture.DEFAULT_CONFIG);
    List<Order> order = List.of(Order.asc("oZg33kd9taw"), Order.desc("qrur9Dvnyt5"));
    Date occurredAfter = DateTimeUtils.toDateTime("2025-04-10T00:00:00.000");
    EventQuery query =
        EventQuery.instance()
            .setProgram("eBAyeGv0exc")
            .setOccurredAfter(occurredAfter)
            .setOrder(order)
            .setPaging(new Paging(1, 10));

    EventsResult events = dhis2.getEvents(query);

    assertNotNull(events);
    assertNotNull(events.getEvents());
    assertSize(10, events.getEvents());

    for (Event ev : events.getEvents()) {
      assertTrue(occurredAfter.before(ev.getOccurredAt()));
    }
  }
}
