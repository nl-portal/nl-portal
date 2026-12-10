/*
 * Copyright 2015-2026 Den Haag, Ritense, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
import { useIntl } from "react-intl";
import CasesList from "../components/CasesList";
import PageGrid from "../components/PageGrid";
import PageHeader from "../components/PageHeader";
import {
  OpenProductThema,
  GetOpenProductThemaTakenDocument,
  GetOpenProductThemaZakenDocument,
} from "@nl-portal/nl-portal-api";
import { skipToken, useQuery } from "@apollo/client/react";
import TasksList from "../components/TasksList";
import { TaakV2, Zaak } from "@nl-portal/nl-portal-api";
import AppContext from "../contexts/AppContext";
import { use } from "react";
import { stringToSlug } from "../utils/string-to-slug";
import { ProductFetchList } from "../components/ProductFetchList";
import { ProductSettings } from "../interfaces/product-types";

interface Props {
  slug: string;
  fetchTasksLengthDefault?: number;
  fetchCasesLengthDefault?: number;
  productenSettings: ProductSettings[];
  children?: ((theme: OpenProductThema) => React.ReactNode) | React.ReactNode;
}

const ThemeOverviewPage = ({
  slug,
  fetchTasksLengthDefault = 5,
  fetchCasesLengthDefault = 4,
  productenSettings,
  children,
}: Props) => {
  const intl = useIntl();
  const { themes, features } = use(AppContext);
  const fetchCasesLength =
    features?.properties.overviewCurrentCasesPreviewLength ??
    fetchCasesLengthDefault;
  const fetchTasksLength =
    features?.properties.overviewCurrentTasksPreviewLength ??
    fetchTasksLengthDefault;
  const theme = themes.find(
    (theme) => stringToSlug(theme.naam) === stringToSlug(slug),
  ) as OpenProductThema | undefined;
  const id = theme?.uuid;

  const { data: takenData, loading: takenLoading } = useQuery(
    GetOpenProductThemaTakenDocument,
    id && fetchTasksLength > 0
      ? { variables: { id, pageSize: fetchTasksLength } }
      : skipToken,
  );
  const { data: zakenData, loading: zakenLoading } = useQuery(
    GetOpenProductThemaZakenDocument,
    id && fetchCasesLength > 0
      ? { variables: { id, pageSize: fetchCasesLength } }
      : skipToken,
  );

  const loading = takenLoading || zakenLoading;
  const taken = (takenData?.getOpenProductThemaTaken as TaakV2[]) ?? [];
  const zaken = (zakenData?.getOpenProductThemaZaken as Zaak[]) ?? [];

  return (
    <PageGrid>
      <PageHeader title={intl.formatMessage({ id: `pageTitles.${slug}` })} />
      {id && fetchTasksLength > 0 && (
        <TasksList
          loading={loading}
          showEmpty={false}
          tasks={taken}
          openInContext={true}
        />
      )}
      {id && fetchCasesLength > 0 && (
        <CasesList
          loading={loading}
          showEmpty={false}
          listView={false}
          cases={zaken}
        />
      )}
      {productenSettings.map((productSettings) => (
        <ProductFetchList
          key={productSettings.titleTranslationId}
          slug={slug}
          productTypeSlug={productSettings.productTypeSlug}
          productLength={5}
          pagination={false}
          {...productSettings}
        />
      ))}
      {typeof children === "function" ? theme && children(theme) : children}
    </PageGrid>
  );
};

export default ThemeOverviewPage;
